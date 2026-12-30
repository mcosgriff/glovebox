package io.cosgriff.glovebox.ui.screens

import io.cosgriff.glovebox.domain.InvoiceFill
import io.cosgriff.glovebox.domain.FilledJob
import io.cosgriff.glovebox.domain.FilledFigure
import io.cosgriff.glovebox.domain.RecommendedItem
import io.cosgriff.glovebox.domain.FindingColour
import io.cosgriff.glovebox.domain.ShopRecommendation
import io.cosgriff.glovebox.ui.service.ShopRecommended
import io.cosgriff.glovebox.ui.service.ClosedRecommendation
import io.cosgriff.glovebox.domain.VinMismatch
import io.cosgriff.glovebox.domain.InvoiceLine
import io.cosgriff.glovebox.domain.LineRole
import io.cosgriff.glovebox.domain.InvoiceFigure
import io.cosgriff.glovebox.domain.OdometerRole
import io.cosgriff.glovebox.ui.service.ReadInvoice
import io.cosgriff.glovebox.ui.service.PageThumb
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.cosgriff.glovebox.domain.InvoiceWord
import io.cosgriff.glovebox.domain.PhotoPages
import io.cosgriff.glovebox.ui.bulletins.BulletinsState
import io.cosgriff.glovebox.domain.VehicleBulletins
import io.cosgriff.glovebox.domain.BulletinProduct
import io.cosgriff.glovebox.domain.BulletinKind
import io.cosgriff.glovebox.domain.Bulletin
import io.cosgriff.glovebox.ui.settings.ImportPreview
import io.cosgriff.glovebox.ui.settings.PlanView
import io.cosgriff.glovebox.ui.settings.PlanLine
import io.cosgriff.glovebox.ui.settings.PlanNoun
import io.cosgriff.glovebox.ui.settings.DoubtLine
import io.cosgriff.glovebox.ui.settings.DoneLine
import io.cosgriff.glovebox.domain.ImportKind
import io.cosgriff.glovebox.domain.ImportMode
import io.cosgriff.glovebox.R
import io.cosgriff.glovebox.data.db.CatalogRuleEntity
import io.cosgriff.glovebox.data.db.ServiceRecordEntity
import io.cosgriff.glovebox.data.db.toEntity
import io.cosgriff.glovebox.data.db.ServiceRecordItemEntity
import io.cosgriff.glovebox.data.db.ServiceRecordJobEntity
import io.cosgriff.glovebox.data.db.ServiceRecordJobPartEntity
import io.cosgriff.glovebox.domain.PartField
import io.cosgriff.glovebox.data.db.ServiceRecordWithItems
import io.cosgriff.glovebox.data.db.TorqueSpecEntity
import io.cosgriff.glovebox.data.db.VehicleEntity
import io.cosgriff.glovebox.data.settings.Settings
import io.cosgriff.glovebox.domain.CatalogRule
import io.cosgriff.glovebox.domain.ComingUp
import io.cosgriff.glovebox.domain.CustomGroup
import io.cosgriff.glovebox.domain.CustomLines
import io.cosgriff.glovebox.domain.DistanceUnit
import io.cosgriff.glovebox.domain.DueRule
import io.cosgriff.glovebox.domain.Interval
import io.cosgriff.glovebox.domain.JobDone
import io.cosgriff.glovebox.domain.LastDone
import io.cosgriff.glovebox.domain.LoggedReading
import io.cosgriff.glovebox.domain.MileageReadings
import io.cosgriff.glovebox.domain.Milestones
import io.cosgriff.glovebox.domain.OdometerReading
import io.cosgriff.glovebox.domain.OpenRecalls
import io.cosgriff.glovebox.domain.ReminderChange
import io.cosgriff.glovebox.domain.ReminderInputs
import io.cosgriff.glovebox.data.log.VehicleLog
import io.cosgriff.glovebox.domain.SavedLine
import io.cosgriff.glovebox.domain.SavedMilestone
import io.cosgriff.glovebox.domain.TableJob
import io.cosgriff.glovebox.domain.MilestoneContinuation
import io.cosgriff.glovebox.domain.ReminderPresentation
import io.cosgriff.glovebox.domain.ScheduleRef
import io.cosgriff.glovebox.domain.ScheduleSummary
import io.cosgriff.glovebox.domain.ScheduleTemplates
import io.cosgriff.glovebox.domain.ServiceCatalog
import io.cosgriff.glovebox.domain.ServiceEntry
import io.cosgriff.glovebox.domain.ServiceLinks
import io.cosgriff.glovebox.domain.ServiceLog
import io.cosgriff.glovebox.domain.TorqueCategory
import io.cosgriff.glovebox.domain.TorqueSource
import io.cosgriff.glovebox.domain.TorqueUnit
import io.cosgriff.glovebox.domain.TrackedItem
import io.cosgriff.glovebox.domain.OilMonths
import io.cosgriff.glovebox.ui.components.OilChange
import io.cosgriff.glovebox.ui.components.OilSource
import io.cosgriff.glovebox.domain.CountedInterval
import io.cosgriff.glovebox.domain.VehicleReminders
import io.cosgriff.glovebox.domain.categoryOf
import io.cosgriff.glovebox.domain.nextDueAfter
import io.cosgriff.glovebox.ui.AppText
import io.cosgriff.glovebox.ui.history.visitRow
import io.cosgriff.glovebox.ui.history.VisitRow
import io.cosgriff.glovebox.data.db.RecallEntity
import io.cosgriff.glovebox.ui.recalls.RecallsState
import io.cosgriff.glovebox.domain.Recalls
import io.cosgriff.glovebox.domain.CustomCount
import io.cosgriff.glovebox.ui.garage.Garage
import io.cosgriff.glovebox.ui.garage.GarageVehicle
import io.cosgriff.glovebox.ui.history.HistoryState
import io.cosgriff.glovebox.ui.history.SortPreview
import io.cosgriff.glovebox.ui.history.RecordDetail
import io.cosgriff.glovebox.ui.history.WorkLine
import io.cosgriff.glovebox.data.db.DraftItem
import io.cosgriff.glovebox.ui.schedule.ItemLog
import io.cosgriff.glovebox.ui.schedule.MilestonesState
import io.cosgriff.glovebox.ui.schedule.ScheduleState
import io.cosgriff.glovebox.ui.service.DueSuggestion
import io.cosgriff.glovebox.ui.service.LogServiceData
import io.cosgriff.glovebox.domain.ShopUse
import io.cosgriff.glovebox.ui.service.LogServiceForm
import io.cosgriff.glovebox.ui.schedule.label
import io.cosgriff.glovebox.ui.service.label
import io.cosgriff.glovebox.ui.service.text
import io.cosgriff.glovebox.ui.service.whatItTakes
import io.cosgriff.glovebox.ui.torque.TorqueSpecsState
import io.cosgriff.glovebox.ui.vehicle.ArchivedVehicle
import io.cosgriff.glovebox.ui.vehicle.MileageReadingsState
import io.cosgriff.glovebox.ui.vehicle.VehicleDetails
import io.cosgriff.glovebox.ui.vehicle.VehicleHome
import java.time.LocalDate

/**
 * Made-up vehicles, records and readings for the screenshot tests. **Public repo: nothing here is
 * anyone's.** The VINs pass the check digit and belong to no vehicle anyone owns; every figure, shop
 * and note is invented.
 *
 * The truck's history is built the way the app builds it: the typical schedule, a few logged
 * services and a reading, put through `:domain`, so the screens show what the app would work out.
 */
object Fixtures {
    /** The day every screen is drawn on, so a reference doesn't change with the calendar. */
    val TODAY: LocalDate = LocalDate.of(2026, 6, 15)
    private val unit = DistanceUnit.MILES

    val truck = VehicleEntity(
        id = 1,
        vin = "JTEBU5JR7K5900001",
        year = 2019,
        make = "Toyota",
        model = "4Runner",
        trim = "SR5",
        nickname = "Blue truck",
        drivetrain = "4WD/4-Wheel Drive/4x4",
        transmission = "Automatic",
        engine = "4.0L V6",
        bodyClass = "Sport Utility Vehicle (SUV)",
        engineCode = "1GR-XX",
        tpms = "Direct",
        series = "XYZ100L",
        plate = "GBX 1234",
        plateRegion = "CO",
        createdOn = LocalDate.of(2024, 3, 2),
        oilSpec = "0W-20",
        oilApproval = "API SP",
        oilCapacity = 6.6,
        oilCapacityUnit = "QUARTS",
        tireSize = "265/70R17 113S",
        wiperDriverIn = 22,
        wiperPassengerIn = 20,
        wiperRearIn = 14,
    )

    val hatch = VehicleEntity(
        id = 2,
        vin = "WVWHV7AJ0DW900002",
        year = 2013,
        make = "Volkswagen",
        model = "GTI",
        nickname = "Hatch",
        createdOn = LocalDate.of(2025, 8, 20),
    )

    /** The typical schedule for the truck, with ids; the transmission and differential fluids untracked. */
    private val templates = ScheduleTemplates.generic(truck.drivetrain, null, unit)
    private val ids: Map<String, Long> = templates.mapIndexed { i, t -> t.key to 11L + i }.toMap()
    private val untracked = setOf("trans-fluid", "diff-fluid")
    private fun id(key: String) = ids.getValue(key)

    /** The oil change in miles alone, as some makers' cards print it, so it counts by Glovebox's months (#517). */
    private val tracked: List<TrackedItem> = templates.filter { it.key !in untracked }.map {
        val counted = if (it.key == "oil") OilMonths.counted(Interval(it.normal.miles, null), oil = true, unit) else CountedInterval(it.normal)
        TrackedItem(id(it.key), it.label, counted.interval, DueRule.WHICHEVER_FIRST, monthsWorkedOut = counted.monthsWorkedOut)
    }

    private fun record(id: Long, monthsAgo: Long, odometer: Int, keys: List<String>, shop: String? = null, cents: Long? = null, notes: String? = null) =
        ServiceRecordWithItems(
            ServiceRecordEntity(id, truck.id, TODAY.minusMonths(monthsAgo), odometer, diy = shop == null, shopName = shop, costCents = cents, notes = notes),
            keys.mapIndexed { i, k -> ServiceRecordItemEntity(id * 10 + i, id, id(k), templates.first { it.key == k }.label, k) },
            emptyList(),
        )

    /** Newest first, as History lists them. */
    val truckRecords: List<ServiceRecordWithItems> = listOf(
        record(103, 3, 62_100, listOf("cabin-air"), shop = "Main Street Auto", cents = 4_850),
        record(102, 4, 61_400, listOf("rotation", "brake-inspect"), notes = "Pads at about half. Rear left rotor has a light lip."),
        record(101, 13, 55_100, listOf("oil", "rotation"), shop = "Main Street Auto", cents = 8_995),
    )

    /**
     * The truck's odometer readings: three years of mileage updates and its service records, with one
     * slipped digit (65,800 where it read about 60,500) for the chart and the list to point at.
     */
    val mileageReadings: MileageReadingsState = MileageReadingsState(
        vehicleName = "2019 Blue truck",
        rows = MileageReadings.rows(
            listOf(
                LoggedReading(1, TODAY.minusMonths(34), 31_200),
                LoggedReading(2, TODAY.minusMonths(26), 38_950),
                LoggedReading(3, TODAY.minusMonths(18), 49_800),
                LoggedReading(4, TODAY.minusMonths(9), 59_800),
                LoggedReading(5, TODAY.minusMonths(7), 65_800),
                LoggedReading(6, TODAY.minusDays(3), 63_480),
            ) + truckRecords.map { LoggedReading(it.record.id, it.record.date, it.record.odometer, fromRecord = true) },
            null,
            unit,
        ),
        swap = null,
        unit = unit,
    )

    /** Six years of a reading a week, a service every six months among them: the chart has to stay readable. */
    val weeklyReadings: MileageReadingsState = MileageReadingsState(
        vehicleName = "2019 Blue truck",
        rows = MileageReadings.rows(
            // About 230 a week, unevenly: more in summer.
            (0 until 6 * 52).runningFold(9_000) { miles, w -> miles + if (w % 52 in 20..32) 320 else 200 }.drop(1).mapIndexed { w, miles ->
                LoggedReading(1_000L + w, TODAY.minusWeeks(6L * 52 - 1 - w), miles, fromRecord = w % 26 == 0)
            },
            null,
            unit,
        ),
        swap = null,
        unit = unit,
    )

    private val truckEntries = truckRecords.map { r -> ServiceEntry(r.record.id, r.record.date, r.record.odometer, r.items.mapNotNull { it.scheduleItemId }.toSet()) }
    private val truckReadings = listOf(OdometerReading(TODAY.minusDays(3), 63_480))
    private val truckOdometer = 63_480

    /** The oil change overdue, the rest counting down, and two jobs not logged yet. */
    val truckComingUp: ComingUp = ReminderPresentation.comingUp(VehicleReminders.statuses(tracked, truckEntries, truckReadings, TODAY))

    /** The hatch: everything logged and in hand. */
    val hatchComingUp: ComingUp = run {
        val oil = TrackedItem(51, "Oil & filter change", Interval(10_000, 12), DueRule.WHICHEVER_FIRST)
        ReminderPresentation.comingUp(
            VehicleReminders.statuses(
                listOf(oil),
                listOf(ServiceEntry(201, TODAY.minusMonths(1), 88_900, setOf(oil.id))),
                listOf(OdometerReading(TODAY.minusDays(1), 89_650)),
                TODAY,
            ),
        )
    }

    val garage = Garage(
        listOf(
            GarageVehicle(truck, truckOdometer, truckComingUp, oil = null, recalls = OpenRecalls(1, "Fuel pump")),
            GarageVehicle(hatch, 89_650, hatchComingUp, oil = null),
        ),
    )

    val vehicleHome = VehicleHome(truck, truckOdometer, DueRule.WHICHEVER_FIRST, truckComingUp, ReminderInputs(tracked, truckEntries, truckReadings))

    val history = HistoryState(listOf(truck, hatch), truck, truckRecords, customLines = CustomCount(lines = 4, wordings = 3), odometer = truckOdometer)

    /** Custom lines as a report might word them: one Glovebox recognises, one the user has a rule for, one neither. */
    val customGroups: List<CustomGroup> = CustomLines.groups(
        listOf(
            SavedLine(1, 101, LocalDate.of(2023, 3, 14), "Water pump gasket replaced", null, null),
            SavedLine(2, 102, LocalDate.of(2025, 6, 2), "Water pump gasket replaced", null, null),
            SavedLine(3, 103, LocalDate.of(2024, 9, 20), "Brakes done", null, null),
            SavedLine(4, 104, LocalDate.of(2024, 9, 20), "Hitch pin replaced", null, null),
        ),
        rules = listOf(CatalogRule("Brakes done", "brake-service")),
    )

    /** Made-up rules, by wording; the last names a line no version has, as one a later version dropped would. */
    val categoryRules: List<CatalogRuleEntity> = listOf(
        CatalogRule("Brakes done", "brake-service"),
        CatalogRule("Tire(s) mounted", "new-tires"),
        CatalogRule("Water pump gasket replaced", "water-pump"),
        CatalogRule("Flux capacitor serviced", "flux-capacitor"),
    ).mapIndexed { i, r -> r.toEntity(TODAY).copy(id = i + 1L) }

    /** Filing those: a made-up water pump reminder starts counting from the later line, and a job on the user's table. */
    val sortPreview = SortPreview(
        lines = 3,
        reminders = listOf(
            ReminderChange(TrackedItem(9, "Water pump", Interval(100_000, null), DueRule.MILEAGE_ONLY), before = null, after = LastDone(LocalDate.of(2025, 6, 2), 58_200)),
        ),
        tableJobs = listOf("Water pump"),
        unit = DistanceUnit.MILES,
    )

    /** The rotation and brake check: the brake check's reminder now counts from it, the rotation has been done again since. */
    val recordDetail: RecordDetail = run {
        val r = truckRecords[1]
        val nextDue = Interval(15_000, 12).nextDueAfter(LastDone(r.record.date, r.record.odometer)).text(unit)
        RecordDetail(
            record = r,
            vehicleName = "2019 Blue truck",
            unit = unit,
            readOnly = false,
            lines = listOf(
                WorkLine(r.items[0].label, ServiceCatalog.categoryOf(r.items[0].catalogId)?.label, AppText.res.getString(R.string.record_done_again), current = false),
                WorkLine(r.items[1].label, ServiceCatalog.categoryOf(r.items[1].catalogId)?.label, AppText.res.getString(R.string.record_next_due, nextDue), current = true),
            ),
            deleteImpact = emptyList(),
        )
    }

    /**
     * A shop visit priced per job (#481), made-up figures: plugs and coils priced as one job, the oil change on its
     * own, the rotation unpriced. The total is above the line prices, so the rest is tax and fees.
     */
    val recordPriced: RecordDetail = run {
        val r = ServiceRecordWithItems(
            ServiceRecordEntity(105, truck.id, truckRecords[0].record.date, 62_400, diy = false, shopName = "Main Street Auto", costCents = 84_340),
            listOf(
                ServiceRecordItemEntity(1050, 105, null, "Spark plugs", catalogId = "spark-plugs", jobId = 1),
                ServiceRecordItemEntity(1051, 105, null, "Ignition coils", catalogId = "ignition-coils", jobId = 1),
                ServiceRecordItemEntity(1052, 105, null, "Oil & filter change", catalogId = "oil", jobId = 2),
                ServiceRecordItemEntity(1053, 105, null, "Tire rotation", catalogId = "rotation"),
            ),
            emptyList(),
            listOf(
                ServiceRecordJobEntity(1, 105, "Replace spark plugs and ignition coils", laborCents = 30_000, partsCents = 42_000, position = 0),
                ServiceRecordJobEntity(2, 105, null, laborCents = 3_000, partsCents = 4_500, position = 1),
            ),
        )
        RecordDetail(
            record = r,
            vehicleName = "2019 Blue truck",
            unit = unit,
            readOnly = false,
            lines = r.items.map { WorkLine(it.label, ServiceCatalog.categoryOf(it.catalogId)?.label, null, current = false) },
            deleteImpact = emptyList(),
        )
    }

    /** A recall fixed at the shop the day the cabin filter was changed: a made-up campaign. */
    private val recallRecord = ServiceRecordWithItems(
        ServiceRecordEntity(104, truck.id, truckRecords[0].record.date, 62_100, diy = false, shopName = "Main Street Auto"),
        listOf(ServiceRecordItemEntity(1040, 104, null, AppText.res.getString(R.string.recall_service_line, Recalls.campaignLabel("26V100000"), "Fuel pump"))),
        emptyList(),
    )

    /** The cabin filter as imported from a report, with that recall's record linked as one visit (#307). */
    val recordInVisit: RecordDetail = run {
        val r = truckRecords[0].let { it.copy(record = it.record.copy(imported = true, visitId = 1)) }
        RecordDetail(
            record = r,
            vehicleName = "2019 Blue truck",
            unit = unit,
            readOnly = false,
            lines = listOf(WorkLine(r.items[0].label, ServiceCatalog.categoryOf(r.items[0].catalogId)?.label, null, current = false)),
            deleteImpact = emptyList(),
            visit = listOf(recallRecord.visitRow(unit)),
            choices = listOf(truckRecords[1].visitRow(unit)),
        )
    }

    /** The same two not linked yet: the record screen offers it. */
    val recordOffer: RecordDetail = recordInVisit.copy(
        record = recordInVisit.record.let { it.copy(record = it.record.copy(visitId = null)) },
        visit = emptyList(),
        offers = listOf(recallRecord.visitRow(unit)),
        choices = listOf(recallRecord.visitRow(unit), truckRecords[1].visitRow(unit)),
    )

    /**
     * The truck's history for the timeline, with its next reminder and one more, older record: brake pads and a
     * Custom line, three weeks before the oil change.
     */
    val historyTimeline: HistoryState = history.copy(
        records = truckRecords + ServiceRecordWithItems(
            ServiceRecordEntity(100, truck.id, TODAY.minusMonths(13).minusDays(20), 54_600, diy = true),
            listOf(
                ServiceRecordItemEntity(1_000, 100, null, "Front brake pads", "front-pads"),
                ServiceRecordItemEntity(1_001, 100, null, "Hitch greased", null),
                ServiceRecordItemEntity(1_002, 100, null, "Sway bar links", "sway-bar-links"),
                ServiceRecordItemEntity(1_003, 100, null, "Fuel filter", "fuel-filter"),
            ),
            emptyList(),
        ),
        next = truckComingUp.next,
    )

    /**
     * Years of made-up records on the truck, more than a screen of them: oil changes every six months with a
     * rotation every other one, for a list long enough to scroll the filters away and bring up Top.
     */
    val longHistory: HistoryState = history.copy(
        records = (0L until 24L).map { i ->
            record(200 + i, 3 + 6 * i, 62_000 - 3_000 * i.toInt(), if (i % 2 == 0L) listOf("oil", "rotation") else listOf("oil"),
                shop = "Main Street Auto".takeIf { i % 3 != 0L }, cents = 6_500L + 100 * i)
        },
        next = truckComingUp.next,
    )

    /** The truck's records with an engine air filter done on its own, so Oil & engine has two jobs to choose between. */
    val historyJobs: HistoryState = history.copy(
        records = truckRecords + ServiceRecordWithItems(
            ServiceRecordEntity(100, truck.id, TODAY.minusMonths(16), 53_200, diy = true),
            listOf(ServiceRecordItemEntity(1_000, 100, null, "Engine air filter", "engine-air")),
            emptyList(),
        ),
    )

    /**
     * History with line prices (#485) on two of the three records, made-up figures: the cabin filter priced in full,
     * the oil change and rotation with labor alone. The brake check has none.
     */
    val historyPriced: HistoryState = history.copy(
        records = listOf(
            truckRecords[0].copy(jobs = listOf(ServiceRecordJobEntity(1, 103, null, laborCents = 1_500, partsCents = 2_850, position = 0))),
            truckRecords[1],
            truckRecords[2].copy(jobs = listOf(ServiceRecordJobEntity(2, 101, "Oil change and tire rotation", laborCents = 4_000, partsCents = null, position = 0))),
        ),
    )

    /** History with the imported cabin filter and the recall's record linked as one visit. */
    val historyWithVisit: HistoryState = history.copy(
        records = listOf(
            truckRecords[0].let { it.copy(record = it.record.copy(imported = true, visitId = 1)) },
            recallRecord.copy(record = recallRecord.record.copy(visitId = 1)),
        ) + truckRecords.drop(1),
    )

    /** A made-up recall on the truck, being marked done on a day it already has a record from the shop. */
    val recall = RecallEntity(
        id = 1, vehicleId = truck.id, campaign = "26V100000", component = "FUEL SYSTEM, GASOLINE:DELIVERY:FUEL PUMP",
        summary = "A made-up summary.", firstSeenOn = TODAY.minusMonths(2),
    )

    /** What the sheet offers when the cabin filter was changed at the shop the same day, as `RecallsState` words it. */
    val markDoneVisits: List<VisitRow> = RecallsState(
        truck, emptyList(), odometer = null,
        records = listOf(truckRecords[0].let { it.copy(record = it.record.copy(date = TODAY)) }),
    ).visitsOn(TODAY)

    /**
     * A made-up service-history file for the truck: two new visits, one that differs from a saved record, one
     * whose reading looks mistyped (left out until ticked), and the reminders an import would move.
     */
    val importPreview: ImportPreview.Ready = ImportPreview.Ready(
        PlanView(
            kind = ImportKind.SERVICE_HISTORY,
            noun = PlanNoun.RECORD,
            total = 4,
            new = listOf(
                PlanLine("Jan 12, 2026 · 60,900 mi", "Oil & filter change · Main Street Auto · $52.00"),
                PlanLine("Aug 3, 2025 · 57,600 mi", "Tire rotation · Main Street Auto"),
            ),
            fills = emptyList(),
            differs = listOf(PlanLine("May 15, 2025 · 55,100 mi", "Oil & filter change, Tire rotation · Main Street Auto · $89.95", "Engine oil & filter, Tire rotation · Main Street Auto · $89.95")),
            same = 0,
            caution = AppText.res.getString(R.string.import_caution_history),
            moves = mapOf(ImportMode.ADD_NEW to listOf("Oil & filter change — next due 70,900 mi")),
            doubts = listOf(DoubtLine(LocalDate.of(2025, 11, 2) to 95_800, "Nov 2, 2025 · 95,800 mi", "35,000 mi above the reading before it", included = false)),
        ),
    ) { _, _ -> }

    /** Made-up bulletins: invented numbers, summaries and links, one of each kind, one found by its wording, and one whose summary says it ended. */
    val bulletins = BulletinsState(
        "2019 Blue truck",
        VehicleBulletins(
            LocalDate.of(2026, 10, 24),
            listOf(
                Bulletin(
                    "90000003", "ZZ-26-01", LocalDate.of(2026, 3, 2), BulletinKind.WARRANTY_EXTENSION, byWording = false,
                    summary = "A made-up warranty extension covering the made-up water pump for 10 years or 150,000 miles.",
                    products = listOf(BulletinProduct("4RUNNER", listOf(2017, 2018, 2019, 2021))), components = listOf("ENGINE"),
                    pdf = "https://static.nhtsa.gov/odi/tsbs/2026/MC-90000003-0001.pdf",
                ),
                Bulletin(
                    "90000002", "ZZ-25-07", LocalDate.of(2025, 8, 14), BulletinKind.OVER_THE_AIR, byWording = false,
                    summary = "A made-up software update for the made-up infotainment unit, sent over the air.",
                    products = listOf(BulletinProduct("4RUNNER", listOf(2019))), components = listOf("ELECTRICAL"), pdf = null,
                ),
                Bulletin(
                    "90000001", "ZZ1", LocalDate.of(2018, 5, 9), BulletinKind.SERVICE_CAMPAIGN, byWording = true,
                    summary = "Technical instructions: made-up limited service campaign ZZ1 expired on March 31, 2019. Replace the made-up bracket.",
                    products = listOf(BulletinProduct("4RUNNER", listOf(2018, 2019))), components = listOf("STRUCTURE"),
                    pdf = "https://static.nhtsa.gov/odi/tsbs/2018/MC-90000001-9999.pdf",
                ),
            ),
        ),
    )

    /** The truck's oil change as its schedule gives it: 7,500 mi with no months, so 9 are Glovebox's (#517). */
    val oilChange: OilChange get() = OilChange(OilMonths.counted(Interval(7_500, null), oil = true, unit), OilSource.TYPICAL)

    val vehicleDetails = VehicleDetails(
        vehicle = truck,
        schedule = ScheduleSummary(tracked = tracked.size, changed = templates.count { it.key !in untracked && it.severe != null }, severe = 0),
        recalls = OpenRecalls(1, "Fuel pump"),
        torqueSpecs = 3,
        documentCount = 2,
        documentBytes = 1_450_000,
        oil = oilChange,
    )

    val schedule: ScheduleState = run {
        ScheduleState(
            vehicle = truck,
            items = templates.map { t ->
                DraftItem(key = t.key, name = t.label, normal = t.normal, severe = t.severe, template = t, tracked = t.key !in untracked)
            },
            templateKeys = templates.associate { it.key to it.key },
            logs = templates.associate { t ->
                val done = ServiceLog.lastDone(id(t.key), truckEntries)
                t.key to ItemLog(done, done, truckRecords.firstOrNull { r -> r.items.any { it.scheduleItemId == id(t.key) } }?.record?.id, entered = false, estimate = null)
            },
            defaultRule = DueRule.WHICHEVER_FIRST,
            missing = emptyList(),
            odometer = truckOdometer,
            notLogged = truckComingUp.notLogged.size,
        )
    }

    /**
     * A made-up flex-fuel schedule, to draw "Runs mostly on E85": the oil on its E85 interval, a job only for
     * severe use, and two ordinary ones. No maker is named.
     */
    val flexSchedule: ScheduleState = run {
        val items = listOf(
            DraftItem(key = "1", name = "Replace engine oil and filter", normal = Interval(5_000, 6), severe = null, own = true, service = "oil", e85 = Interval(2_500, 3), useE85 = true),
            DraftItem(key = "2", name = "Rotate tires", normal = Interval(5_000, 6), severe = null, own = true, service = "rotation"),
            DraftItem(key = "3", name = "Replace engine air filter", normal = Interval(30_000, 36), severe = null, own = true, service = "engine-air"),
            DraftItem(key = "4", name = "Replace rear differential oil · towing or heavy loads", normal = Interval(30_000, 36), severe = null, own = true, service = "rear-diff", severeOnly = true),
        )
        ScheduleState(
            vehicle = truck,
            items = items,
            templateKeys = items.associate { it.key to null },
            logs = emptyMap(),
            defaultRule = DueRule.WHICHEVER_FIRST,
            missing = emptyList(),
            odometer = truckOdometer,
            notLogged = 0,
        )
    }

    val milestones: MilestonesState = run {
        val done = truckEntries.flatMap { e -> e.itemIds.map { JobDone(it.toString(), e.date, e.odometer, e.odometer, e.id) } }
        val list = Milestones.generate(tracked, Milestones.startFor(done, truckOdometer), truckOdometer)
        MilestonesState(
            vehicleId = 1,
            vehicleName = "2019 Blue truck",
            milestones = Milestones.status(list, done, truckOdometer, continues = true),
            current = truckOdometer,
            swap = null,
            unit = unit,
            hasMileageItems = true,
            fromTable = false,
        )
    }

    /**
     * A made-up maker's table on a 10,000 grid to 60,000, carried on past its last column (#568): oil and brakes
     * at every column, plugs every 30,000, and a belt shown once, which isn't carried on.
     */
    val milestonesContinued: MilestonesState = run {
        val oil = TableJob("Change oil and filter", "oil")
        val brakes = TableJob("Inspect brakes")
        val plugs = TableJob("Replace spark plugs")
        val belt = TableJob("Replace timing belt")
        val table = (1..6).map { i ->
            val at = i * 10_000
            SavedMilestone(i.toLong(), at, listOfNotNull(oil, brakes, plugs.takeIf { at % 30_000 == 0 }, belt.takeIf { at == 60_000 }), orMonths = i * 12)
        }
        val laid = MilestoneContinuation.laidOut(table, repeatsEvery = null, fromMaker = true, later = emptyList(), current = truckOdometer)
        MilestonesState(
            vehicleId = 1,
            vehicleName = "2016 Silver hatchback",
            milestones = Milestones.status(laid.milestones, emptyList(), truckOdometer, continues = false),
            current = truckOdometer,
            swap = null,
            unit = unit,
            hasMileageItems = true,
            fromTable = true,
            table = table,
            startedFrom = "From the Sample Motors Maintenance Guide, 2016 hatchback.",
            continuedAfter = laid.endsAt,
            notContinued = laid.notContinued.map { it.name },
        )
    }

    val settings = Settings()

    /** The hatch, sold, with its history kept (board Archived). */
    val archived = listOf(ArchivedVehicle(hatch.copy(archivedOn = TODAY.minusMonths(2)), finalOdometer = 128_400, records = 14, photos = 9))

    val torque = TorqueSpecsState(
        vehicle = truck,
        specs = listOf(
            // Invented figures, not any vehicle's: a reference image is no place for a real torque value.
            TorqueSpecEntity(31, truck.id, "Skid plate bolts", TorqueCategory.ENGINE.name, socketSize = "12 mm", newtonMeters = 37.0),
            TorqueSpecEntity(32, truck.id, "Step bar brackets", TorqueCategory.WHEELS.name, socketSize = "17 mm", newtonMeters = 64.0, source = TorqueSource.FACTORY.name),
            TorqueSpecEntity(33, truck.id, "Spare tire carrier", TorqueCategory.WHEELS.name, note = "Look this one up before the next tire change"),
        ),
        settingsUnit = TorqueUnit.FOOT_POUND,
    )

    /** A new service, opened from the overdue oil change, with the reading still to type. */
    fun logService(): LogServiceForm {
        val refs = templates.map { ScheduleRef(id(it.key), it.label, it.key, tracked = it.key !in untracked) }
        val lines = ServiceCatalog.forVehicle(refs)
        val oil = lines.options.first { it.id == "oil" }
        return LogServiceForm(editing = false, today = { TODAY }).apply {
            data = LogServiceData(
                vehicleName = "2019 Blue truck",
                lines = lines,
                due = listOf(DueSuggestion(oil.id, oil.label, overdue = true)),
                log = VehicleLog(
                    vehicle = truck, items = emptyList(), records = truckRecords, readings = emptyList(), swap = null, entries = truckEntries, updates = truckReadings,
                    tracked = tracked, lead = settings.leadFor(unit), defaultRule = settings.defaultRule, answering = ServiceLinks.answering(refs),
                ),
                readings = ServiceLog.readings(truckEntries, truckReadings),
                lastOdometer = truckOdometer,
                specs = truck.whatItTakes(),
                original = null,
            )
            categoryId = lines.categoryOf(oil.id)!!.id
            toggle(oil.id)
        }
    }

    /**
     * The same, logged from a shop's itemized invoice (#481), made-up figures: plugs and coils priced together as
     * one job, the oil change on its own, and the rotation not priced.
     */
    fun logServicePriced(): LogServiceForm = logService().apply {
        listOf("spark-plugs", "ignition-coils", "rotation").forEach(::toggle)
        diy = false
        shopName = "Main Street Auto"
        costText = "843.40"
        val byLine = jobs.associateBy { it.lines.single() }
        join(byLine.getValue("ignition-coils").id, byLine.getValue("spark-plugs").id)
        setLabor(byLine.getValue("spark-plugs").id, "300.00")
        setParts(byLine.getValue("spark-plugs").id, "420.00")
        setLabor(byLine.getValue("oil").id, "30.00")
        setParts(byLine.getValue("oil").id, "45.00")
    }

    /**
     * A shop's emailed invoice read into a new service (#484), made-up shop, VIN ending and figures: an alignment with
     * its labor and parts, a brake inspection whose labor no sum agreed with (left blank and outlined), a total that
     * didn't read, and an invoice VIN that isn't the truck's.
     */
    val invoiceFill = InvoiceFill(
        date = LocalDate.of(2026, 6, 2),
        odometer = 62_410,
        shop = "Main Street Auto",
        totalCents = null,
        jobs = listOf(
            FilledJob("Front Wheel Alignment", filed = null, guesses = listOf("alignment"), laborCents = 12_995, partsCents = 0, laborUnread = false, partsUnread = false),
            FilledJob("Brake Inspection", filed = null, guesses = emptyList(), laborCents = null, partsCents = 0, laborUnread = true, partsUnread = false),
        ),
        recommendations = listOf(RecommendedItem("Coolant Flush", 15_999)),
        odometerIn = null,
        vinMismatch = VinMismatch("4821", "1937"),
        unread = setOf(FilledFigure.TOTAL),
        leftOut = emptyList(),
    )

    val readInvoice = ReadInvoice(
        invoiceFill,
        listOf(
            InvoiceLine(1, listOf("Main Street Auto", "Invoice #20417")),
            InvoiceLine(1, listOf("06/02/2026")),
            InvoiceLine(1, listOf("Odometer Out: 62410")),
            InvoiceLine(1, listOf("Front Wheel Alignment", "SUBTOTAL: $129.95")),
            InvoiceLine(1, listOf("Labor: $129.95")),
            InvoiceLine(2, listOf("Brake Inspection", "SUBTOTAL: $45.00")),
            InvoiceLine(2, listOf("Labor: $44.00")),
            InvoiceLine(2, listOf("Coolant Flush", "$159.99")),
            InvoiceLine(2, listOf("Sales Tax: $12.32")),
        ),
        listOf(
            listOf(LineRole.Shop),
            listOf(LineRole.Date),
            listOf(LineRole.Odometer(OdometerRole.OUT, 62_410, taken = true)),
            listOf(LineRole.Work(0)),
            listOf(LineRole.Figure(InvoiceFigure.LABOR, 12_995, job = 0, taken = true)),
            listOf(LineRole.Work(1)),
            listOf(LineRole.Figure(InvoiceFigure.LABOR, 4_400, job = 1, taken = false)),
            listOf(LineRole.Recommended),
            listOf(LineRole.Figure(InvoiceFigure.TAX, 1_232, job = null, taken = null)),
        ),
    )

    private val pageWord = InvoiceWord("SERVICES", page = 0, left = 120f, top = 900f, right = 420f, bottom = 940f, confidence = 92f)

    /** Three photographed pages of a made-up paper invoice (#513): two read, the third still being read. No photos: the tiles are plain. */
    val invoicePagesReading: PhotoPages = PhotoPages()
        .add("record-page-1.jpg").add("record-page-2.jpg").add("record-page-3.jpg")
        .read("record-page-1.jpg", listOf(pageWord), millis = 5200)
        .read("record-page-2.jpg", emptyList(), millis = 4800)

    val invoicePagesRead: PhotoPages = invoicePagesReading.read("record-page-3.jpg", listOf(pageWord), millis = 6100)

    /** A page's picture as a plain tile: the fixtures have no photos. */
    val pageThumb: PageThumb = { _, description, modifier ->
        Surface(
            modifier.semantics { contentDescription = description },
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {}
    }

    /** A new service filled from [invoiceFill], nothing saved yet. */
    fun logServiceFromInvoice(): LogServiceForm = logService().apply {
        fill(invoiceFill, notes = "")
        invoice = readInvoice
    }

    /** A made-up shop's kept recommendation (#572), from a made-up record. */
    private fun kept(
        id: Long,
        text: String,
        cents: Long?,
        line: String?,
        date: LocalDate,
        shop: String? = "Cedar Hollow Auto & Truck",
        area: String? = null,
        finding: String? = null,
        colour: FindingColour? = null,
    ) = ShopRecommendation(id, recordId = 900 + id, date = date, shop = shop, item = RecommendedItem(text, cents, area, finding, colour), line = line)

    /** The Coolant System Service this made-up shop recommended earlier, which a new invoice's replaces. */
    private val earlierCoolant = kept(1, "Coolant System Service", 22_999, "coolant", LocalDate.of(2026, 3, 5))

    /**
     * An invoice with an inspection report read into a new service (#572, board RecommendedLog), made-up shop, work
     * and prices: a red finding with the work for it, a red one under work no line fits, a yellow finding alone, work
     * that replaces the shop's earlier recommendation, and some let go. Chosen row by row: three kept, one in the notes,
     * one let go.
     */
    fun logServiceRecommended(): LogServiceForm = logService().apply {
        toggle("oil")
        shops = listOf(ShopUse("Cedar Hollow Auto & Truck", LocalDate.of(2026, 3, 5), 900))
        data = data!!.copy(openRecommendations = listOf(earlierCoolant))
        fill(
            invoiceFill.copy(
                shop = "Cedar Hollow Auto & Truck",
                vinMismatch = null,
                jobs = listOf(FilledJob("Replace Front Brake Pads & Rotors", filed = null, guesses = emptyList(), laborCents = 45_240, partsCents = 42_000, laborUnread = false, partsUnread = false)),
                recommendations = listOf(
                    RecommendedItem("Replace CV Axle Assembly", 57_420, "Axles", "Driver side axle boot torn", FindingColour.RED),
                    RecommendedItem("Electrical Diagnosis", 18_900, "Lights", "Fog lights not working", FindingColour.RED),
                    RecommendedItem("Oil pan seeping", null, "Fluid Leaks", colour = FindingColour.AMBER),
                    RecommendedItem("Coolant System Service", 23_999),
                    RecommendedItem("Wiper Blade Replacement", 4_999),
                ),
            ),
            notes = "",
        )
        toggleKeep(2)
        toggleNote(2)
        toggleKeep(4)
    }

    /**
     * Logging coolant and a battery done by the owner (#572, board RecommendedLogDone), with the made-up shop's open
     * recommendations for both: done with these?
     */
    fun logServiceDone(): LogServiceForm = logService().apply {
        toggle("oil")
        toggle("coolant")
        toggle("battery")
        data = data!!.copy(
            openRecommendations = listOf(
                kept(2, "Coolant System Service", 23_999, "coolant", LocalDate.of(2026, 6, 2)),
                kept(3, "Battery Replacement", 28_900, "battery", LocalDate.of(2026, 6, 2)),
                kept(4, "Wiper Blade Replacement", 4_999, "wipers", LocalDate.of(2026, 6, 2)),
            ),
        )
    }

    /**
     * A history import's records look like the work for two open recommendations (#593, board ImportDone): made-up
     * shop, work, prices and dates; the second unticked.
     */
    val importDone = listOf(
        DoneLine(kept(12, "Coolant System Service", 23_999, "coolant", LocalDate.of(2026, 3, 5)), "Matches Engine coolant, in the record of Apr 1, 2026.", ticked = true),
        DoneLine(kept(13, "Wiper Blade Replacement", 4_999, "wipers", LocalDate.of(2026, 3, 5)), "Matches Wiper blades, in the record of Sep 1, 2026.", ticked = false),
    )

    /** The vehicle's kept recommendations (#572, board RecommendedList): made-up shops, work and prices. */
    val shopRecommended = ShopRecommended(
        vehicleName = "2019 Blue truck",
        open = listOf(
            kept(5, "Replace CV Axle Assembly", 57_420, "cv-axle", LocalDate.of(2026, 6, 2), area = "Axles", finding = "Driver side axle boot torn", colour = FindingColour.RED),
            kept(6, "Electrical Diagnosis", 18_900, null, LocalDate.of(2026, 6, 2), area = "Lights", finding = "Fog lights not working", colour = FindingColour.RED),
            kept(7, "Oil pan seeping", null, "oil-pan-gasket", LocalDate.of(2026, 6, 2), area = "Fluid Leaks", colour = FindingColour.AMBER),
            kept(8, "Transmission Fluid Exchange", 38_999, "trans-fluid", LocalDate.of(2026, 6, 2)),
            kept(9, "Power Steering Fluid Service", 21_999, "power-steering", LocalDate.of(2026, 1, 12), shop = "Pine Ridge Tire & Lube"),
        ),
        closed = listOf(
            ClosedRecommendation(kept(10, "Coolant System Service", 23_999, "coolant", LocalDate.of(2026, 3, 5)).copy(doneBy = 120, doneOn = LocalDate.of(2026, 6, 10)), doneLine = "Engine coolant"),
            ClosedRecommendation(kept(11, "Wiper Blade Replacement", 4_999, "wipers", LocalDate.of(2026, 3, 5)).copy(closedOn = LocalDate.of(2026, 6, 12))),
        ),
    )

    /**
     * A shop's invoice for plugs and coils priced as one job, its parts itemized (#502), made-up figures: the plug
     * row open with its total filled in, the coil row closed, and a grease row whose price each is left blank ($20.00
     * for 3). Shop supplies and tax on the whole invoice, and everything adds up to the total.
     */
    fun logServiceItemized(): LogServiceForm = logService().apply {
        // Only the one job, so the rows fit the window.
        listOf("oil", "spark-plugs", "ignition-coils").forEach(::toggle)
        diy = false
        shopName = "Main Street Auto"
        val byLine = jobs.associateBy { it.lines.single() }
        join(byLine.getValue("ignition-coils").id, byLine.getValue("spark-plugs").id)
        val plugs = byLine.getValue("spark-plugs").id
        setLabor(plugs, "300.00")
        itemize(plugs)
        val first = jobs.first { it.id == plugs }.rows!!.single().id
        typeRow(plugs, first, PartField.TOTAL, "")
        nameRow(plugs, first, "Spark plug, iridium")
        typeRow(plugs, first, PartField.QUANTITY, "4")
        typeRow(plugs, first, PartField.EACH, "12.50")
        tagRow(plugs, first, "spark-plugs")
        addRow(plugs)
        val coil = jobs.first { it.id == plugs }.rows!!.last().id
        // Picked from the job's lines, so named by its line.
        pickPart(plugs, coil, "ignition-coils")
        typeRow(plugs, coil, PartField.QUANTITY, "4")
        typeRow(plugs, coil, PartField.EACH, "92.50")
        toggleRow(coil)
        addRow(plugs)
        val grease = jobs.first { it.id == plugs }.rows!!.last().id
        nameRow(plugs, grease, "Dielectric grease")
        typeRow(plugs, grease, PartField.QUANTITY, "3")
        typeRow(plugs, grease, PartField.TOTAL, "20.00")
        toggleRow(grease)
        shopSuppliesText = "18.50"
        taxText = "52.10"
        costText = "810.60"
    }

    /**
     * A record whose plugs and coils job is itemized (#502), made-up figures, with shop supplies and tax entered; the
     * total is above everything entered, so what is left is other charges.
     */
    val recordItemized: RecordDetail = run {
        val r = ServiceRecordWithItems(
            ServiceRecordEntity(
                106, truck.id, truckRecords[0].record.date, 62_400, diy = false, shopName = "Main Street Auto", costCents = 89_000,
                shopSuppliesCents = 1_850, taxCents = 5_210,
            ),
            listOf(
                ServiceRecordItemEntity(1060, 106, null, "Spark plugs", catalogId = "spark-plugs", jobId = 1),
                ServiceRecordItemEntity(1061, 106, null, "Ignition coils", catalogId = "ignition-coils", jobId = 1),
                ServiceRecordItemEntity(1062, 106, null, "Oil & filter change", catalogId = "oil", jobId = 2),
                ServiceRecordItemEntity(1063, 106, null, "Tire rotation", catalogId = "rotation"),
            ),
            emptyList(),
            listOf(
                ServiceRecordJobEntity(1, 106, "Remove & replace spark plugs and coils", laborCents = 30_000, position = 0),
                ServiceRecordJobEntity(2, 106, null, laborCents = 3_000, partsCents = 4_500, position = 1),
            ),
            listOf(
                ServiceRecordJobPartEntity(1, 1, "Spark plug, iridium", quantityMilli = 4_000, eachCents = 1_250, totalCents = 5_000, itemId = 1060, position = 0),
                ServiceRecordJobPartEntity(2, 1, "Ignition coil", quantityMilli = 4_000, eachCents = 9_250, totalCents = 37_000, itemId = 1061, position = 1),
                ServiceRecordJobPartEntity(3, 1, "Dielectric grease", quantityMilli = 3_000, totalCents = 2_000, position = 2),
            ),
        )
        RecordDetail(
            record = r,
            vehicleName = "2019 Blue truck",
            unit = unit,
            readOnly = false,
            lines = r.items.map { WorkLine(it.label, ServiceCatalog.categoryOf(it.catalogId)?.label, null, current = false) },
            deleteImpact = emptyList(),
        )
    }
}
