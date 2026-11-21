package io.cosgriff.glovebox.ui.settings

import io.cosgriff.glovebox.ui.garage.TIMEOUT
import io.cosgriff.glovebox.ui.garage.closeWhenIdle
import io.cosgriff.glovebox.ui.garage.testDatabase
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlin.properties.ReadOnlyProperty
import androidx.lifecycle.SavedStateHandle
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.encodeToSavedState
import androidx.test.core.app.ApplicationProvider
import io.cosgriff.glovebox.data.db.ServiceLogWriter
import io.cosgriff.glovebox.data.db.MakersSchedules
import io.cosgriff.glovebox.data.db.MilestoneWriter
import io.cosgriff.glovebox.data.db.ScheduleItems
import io.cosgriff.glovebox.data.db.TorqueSpecWriter
import io.cosgriff.glovebox.data.crypto.PhotoCrypto
import io.cosgriff.glovebox.data.db.GloveboxDatabase
import io.cosgriff.glovebox.data.db.VehicleEntity
import io.cosgriff.glovebox.data.photo.DocumentStore
import io.cosgriff.glovebox.data.photo.RecordPhotoStore
import io.cosgriff.glovebox.data.settings.SettingsRepository
import io.cosgriff.glovebox.ui.service.RecordActions
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import androidx.navigation3.runtime.serialization.NavKeySerializer
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.Closeable
import java.time.LocalDate

/**
 * What the settings, export, about and welcome tests share: a real in-memory database (through Android's own
 * driver, as `:data`'s tests build it), the real settings store, and the app's classes built over them the way
 * Hilt builds them. Nothing here is a mock; the encryption key store is the one thing Robolectric lacks, and no
 * test here reaches it.
 *
 * Use it as a rule (`@get:Rule(order = 0)`), outside the compose rule, so the database closes after the screens
 * that read it have gone.
 */
class TestGraph : org.junit.rules.ExternalResource(), Closeable {
    val context: Context = ApplicationProvider.getApplicationContext()
    val db: GloveboxDatabase = testDatabase(context)
    val settings = SettingsRepository(context)
    val crypto = PhotoCrypto(context)
    val photos = RecordPhotoStore(context, crypto, db.service(), db.vehicles(), db.documents())
    val documents = DocumentStore(context, crypto, db.documents(), photos)
    val actions = RecordActions(db.service(), db.recalls(), ServiceLogWriter(db), photos)

    /** The writers an import hands its plan to; no maker's list ships here. */
    val scheduleItems = ScheduleItems(MakersSchedules({ emptyList() }, db), db)
    val torqueWriter = TorqueSpecWriter(db)
    val milestoneWriter = MilestoneWriter(db)

    /** For the singletons that launch on the application's scope. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Adds a made-up vehicle with a first reading; returns its id. */
    suspend fun vehicle(
        year: Int = 2019,
        make: String = "Toyota",
        model: String = "4Runner",
        firstReading: Int? = 30_000,
        nickname: String? = null,
        distanceUnit: String? = null,
        created: LocalDate = LocalDate.of(2023, 1, 1),
    ): Long {
        val base = VehicleEntity(vin = null, year = year, make = make, model = model, nickname = nickname, createdOn = created)
        return db.vehicles().add(if (distanceUnit != null) base.copy(distanceUnit = distanceUnit) else base, firstReading)
    }

    /**
     * The settings store is one per process, so it outlives a test; every test starts from the defaults.
     * Nothing in the app clears it short of a wipe, so the store is reached the way the app's own delegate
     * holds it.
     */
    suspend fun resetSettings() {
        settingsStore(context).edit { it.clear() }
    }

    /** As a rule, ordered outside the compose rule, it closes only once the screen has gone. */
    override fun after() = close()

    override fun close() {
        appScope.cancel()
        db.closeWhenIdle()
    }
}

@Suppress("UNCHECKED_CAST")
private fun settingsStore(context: Context): DataStore<Preferences> {
    val field = Class.forName("io.cosgriff.glovebox.data.settings.SettingsRepositoryKt").getDeclaredField("dataStore\$delegate")
    field.isAccessible = true
    val delegate = field.get(null) as ReadOnlyProperty<Context, DataStore<Preferences>>
    return delegate.getValue(context, Context::storeName)
}

/** Any property will do: the delegate goes by the context alone. */
private val Context.storeName: String get() = "settings"

/** A SavedStateHandle as the nav host hands one to a screen's ViewModel: holding the route it was opened with. */
fun routeHandle(route: NavKey): SavedStateHandle =
    SavedStateHandle(mapOf(ROUTE_KEY to encodeToSavedState(NavKeySerializer(), route)))

/** The nav host's key for the route (`Navigation.kt`); a test can't reach the private constant. */
private const val ROUTE_KEY = "io.cosgriff.glovebox.route"

/**
 * ViewModels launch on Main; here that is a test dispatcher, so their work runs as soon as it is started.
 *
 * A ViewModel handed to [keep] is cleared, and what it started has finished, before Main is put back. Work it
 * left running (a `WhileSubscribed` state keeps its upstream for 5 s, a query comes back from Room's thread) would
 * otherwise reach for Main while it is being reset: "Dispatchers.Main is used concurrently with setting it" (#640).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {
    private val store = ViewModelStore()
    private val jobs = mutableListOf<Job>()

    /** [made], cleared at the end of the test, before Main is put back. */
    fun <T : ViewModel> keep(made: T): T {
        jobs += made.viewModelScope.coroutineContext.job
        val key = "${made.javaClass.name}#${jobs.size}"
        ViewModelProvider.create(store, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <V : ViewModel> create(modelClass: Class<V>): V = made as V
        })[key, made.javaClass]
        return made
    }

    override fun starting(description: Description) = Dispatchers.setMain(UnconfinedTestDispatcher())

    override fun finished(description: Description) {
        store.clear()
        runBlocking { withTimeout(TIMEOUT) { jobs.joinAll() } }
        Dispatchers.resetMain()
    }
}

/**
 * Waits, in real time, until [check] holds. The database and the settings store answer on their own threads,
 * so a test's virtual clock can't wait for them.
 */
suspend fun eventually(timeoutMs: Long = TIMEOUT, check: suspend () -> Boolean) = withContext(Dispatchers.Default) {
    withTimeout(timeoutMs) {
        while (!check()) delay(10)
    }
}

/** The first value of a screen's state that satisfies [check], waited for in real time while subscribed. */
suspend fun <T> kotlinx.coroutines.flow.Flow<T>.awaitValue(timeoutMs: Long = TIMEOUT, check: (T) -> Boolean): T = withContext(Dispatchers.Default) {
    withTimeout(timeoutMs) { first(check) }
}

/** A string as the screens word it, in the app's language. */
fun text(@androidx.annotation.StringRes id: Int, vararg args: Any): String = io.cosgriff.glovebox.ui.AppText.res.getString(id, *args)

/** A counted string as the screens word it. */
fun counted(@androidx.annotation.PluralsRes id: Int, n: Int, vararg args: Any): String = io.cosgriff.glovebox.ui.AppText.res.getQuantityString(id, n, *args)

/** Draws [content] in the app's theme on its page colour, as the nav host does. */
fun androidx.compose.ui.test.junit4.ComposeContentTestRule.show(content: @androidx.compose.runtime.Composable () -> Unit) = setContent {
    io.cosgriff.glovebox.ui.theme.GloveboxTheme(io.cosgriff.glovebox.data.settings.ThemeMode.LIGHT) {
        androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) { content() }
    }
}

/**
 * Waits, in real time, until [condition] holds. The compose rule's own wait doesn't run Robolectric's main looper,
 * where a ViewModel's work resumes once the database or the settings store has answered, so this runs it each time.
 */
fun androidx.compose.ui.test.junit4.ComposeContentTestRule.waitFor(timeoutMs: Long = TIMEOUT, condition: () -> Boolean) =
    waitUntil(timeoutMs) {
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        condition()
    }

/** Waits, in real time, until something on screen reads [text]. */
fun androidx.compose.ui.test.junit4.ComposeContentTestRule.waitForText(text: String, substring: Boolean = false, timeoutMs: Long = TIMEOUT) =
    waitFor(timeoutMs) { onAllNodes(androidx.compose.ui.test.hasText(text, substring = substring), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }

/**
 * [io.cosgriff.glovebox.ui.screens.ScreenshotApp] with a `FragmentActivity` to draw in, for the screens that ask for
 * the phone's lock and so need one. The debug manifest has none that isn't Hilt's, so it is registered here.
 */
class FragmentHostApp : android.app.Application() {
    override fun onCreate() {
        super.onCreate()
        io.cosgriff.glovebox.ui.AppText.install(this)
        org.robolectric.Shadows.shadowOf(packageManager).addOrUpdateActivity(
            android.content.pm.ActivityInfo().apply {
                name = androidx.fragment.app.FragmentActivity::class.java.name
                packageName = this@FragmentHostApp.packageName
            },
        )
    }
}
