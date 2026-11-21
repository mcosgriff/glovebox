package io.cosgriff.glovebox.data.db

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import io.cosgriff.glovebox.domain.CatalogRule
import io.cosgriff.glovebox.domain.CatalogRules
import io.cosgriff.glovebox.domain.DistanceConversion
import io.cosgriff.glovebox.domain.DistanceKind
import io.cosgriff.glovebox.domain.DistanceUnit
import io.cosgriff.glovebox.domain.FindingColour
import io.cosgriff.glovebox.domain.RecommendedItem
import io.cosgriff.glovebox.domain.ShopRecommendation
import io.cosgriff.glovebox.domain.TakesItem
import io.cosgriff.glovebox.domain.WhatItTakes
import java.time.LocalDate

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles WHERE archivedOn IS NULL ORDER BY createdOn")
    fun observeActive(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE archivedOn IS NOT NULL ORDER BY archivedOn DESC")
    fun observeArchived(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    fun observe(id: Long): Flow<VehicleEntity?>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    suspend fun byId(id: Long): VehicleEntity?

    @Query("SELECT * FROM vehicles WHERE archivedOn IS NULL")
    suspend fun active(): List<VehicleEntity>

    /** Garage first in the order it shows them, then archived vehicles, most recently sold first. */
    @Query("SELECT * FROM vehicles ORDER BY archivedOn IS NOT NULL, archivedOn DESC, createdOn")
    suspend fun all(): List<VehicleEntity>

    @Query("UPDATE vehicles SET recallsCheckedOn = :date WHERE id = :id")
    suspend fun setRecallsChecked(id: Long, date: LocalDate)

    /** [date] is the day it was sold; null moves it back to the garage. */
    @Query("UPDATE vehicles SET archivedOn = :date WHERE id = :id")
    suspend fun setArchived(id: Long, date: LocalDate?)

    /** Added to a vehicle that had none, or a saved one corrected (#468): the VIN alone, nothing decoded from it. */
    @Query("UPDATE vehicles SET vin = :vin WHERE id = :id")
    suspend fun setVin(id: Long, vin: String)

    /**
     * The VIN looked up again (#462): each column is filled only while it is empty (null or blank), in the one
     * statement, so nothing the owner typed or corrected is replaced, not even an edit saved while the lookup was
     * out. The drivetrain isn't here: it is the owner's pick, never filled for them. Written only through
     * `VehicleFromVin.fill`, which maps the lookup's fields to these columns.
     */
    @Query(
        """UPDATE vehicles SET bodyClass = COALESCE(NULLIF(TRIM(bodyClass), ''), :bodyClass),
            engine = COALESCE(NULLIF(TRIM(engine), ''), :engine), fuel = COALESCE(NULLIF(TRIM(fuel), ''), :fuel),
            transmission = COALESCE(NULLIF(TRIM(transmission), ''), :transmission),
            engineCode = COALESCE(NULLIF(TRIM(engineCode), ''), :engineCode), tpms = COALESCE(NULLIF(TRIM(tpms), ''), :tpms),
            series = COALESCE(NULLIF(TRIM(series), ''), :series)
            WHERE id = :id""",
    )
    suspend fun fillFromVin(
        id: Long,
        bodyClass: String?,
        engine: String?,
        fuel: String?,
        transmission: String?,
        engineCode: String?,
        tpms: String?,
        series: String?,
    )

    // Single-column writes, so an edit never puts back a stale copy of the rest of the row.
    @Query("UPDATE vehicles SET nickname = :nickname WHERE id = :id")
    suspend fun setNickname(id: Long, nickname: String?)

    @Query("UPDATE vehicles SET plate = :plate, plateRegion = :region WHERE id = :id")
    suspend fun setPlate(id: Long, plate: String?, region: String?)

    /** A VehicleCheckIn as stored: null follows the default, 0 is off. */
    @Query("UPDATE vehicles SET mileageCheckInDays = :days WHERE id = :id")
    suspend fun setMileageCheckIn(id: Long, days: Int?)

    /** The owner's own oil change interval (#517), as typed in the vehicle's unit; [months] null follows the miles. Both null is "Use the maker's". */
    @Query("UPDATE vehicles SET ownOilMiles = :miles, ownOilMonths = :months WHERE id = :id")
    suspend fun setOwnOil(id: Long, miles: Int?, months: Int?)

    /** The owner's answer to which gearbox the vehicle has (#549), a `Gearbox` name; null is "Don't know". */
    @Query("UPDATE vehicles SET gearbox = :gearbox WHERE id = :id")
    suspend fun setGearbox(id: Long, gearbox: String?)

    /** Fills in the engine for a vehicle that has none on record; one that has is left exactly as it is. */
    @Query("UPDATE vehicles SET engine = :engine WHERE id = :id AND (engine IS NULL OR TRIM(engine) = '')")
    suspend fun setEngineIfBlank(id: Long, engine: String)

    /** Fills in the powertrain for a vehicle that has none on record, as [setEngineIfBlank] does the engine. */
    @Query("UPDATE vehicles SET powertrain = :powertrain WHERE id = :id AND powertrain IS NULL")
    suspend fun setPowertrainIfBlank(id: Long, powertrain: String)

    /** Fills in the body style for a vehicle that has none on record, as [setPowertrainIfBlank] does the powertrain. */
    @Query("UPDATE vehicles SET bodyStyle = :bodyStyle WHERE id = :id AND bodyStyle IS NULL")
    suspend fun setBodyStyleIfBlank(id: Long, bodyStyle: String)

    @Query(
        "UPDATE vehicles SET oilSpec = :grade, oilApproval = :approval, oilCapacity = :capacity, oilCapacityUnit = :unit, " +
            "oilFilter = :filter WHERE id = :id",
    )
    suspend fun setOil(id: Long, grade: String?, approval: String?, capacity: Double?, unit: String?, filter: String?)

    @Query(
        "UPDATE vehicles SET tireSize = :front, tireSizeRear = :rear, tirePressureFront = :pFront, tirePressureRear = :pRear, " +
            "tirePressureSpare = :pSpare, tirePressureUnit = :pUnit WHERE id = :id",
    )
    suspend fun setTires(id: Long, front: String?, rear: String?, pFront: Int?, pRear: Int?, pSpare: Int?, pUnit: String?)

    @Query("UPDATE vehicles SET transmissionFluid = :value WHERE id = :id")
    suspend fun setTransmissionFluid(id: Long, value: String?)

    @Query("UPDATE vehicles SET differentialOil = :value WHERE id = :id")
    suspend fun setDifferentialOil(id: Long, value: String?)

    @Query("UPDATE vehicles SET transferCaseOil = :value WHERE id = :id")
    suspend fun setTransferCaseOil(id: Long, value: String?)

    @Query("UPDATE vehicles SET coolantType = :value WHERE id = :id")
    suspend fun setCoolant(id: Long, value: String?)

    @Query("UPDATE vehicles SET brakeFluid = :value WHERE id = :id")
    suspend fun setBrakeFluid(id: Long, value: String?)

    @Query("UPDATE vehicles SET engineAirFilter = :engine, cabinAirFilter = :cabin WHERE id = :id")
    suspend fun setAirFilters(id: Long, engine: String?, cabin: String?)

    @Query("UPDATE vehicles SET sparkPlug = :part, sparkPlugGap = :gap WHERE id = :id")
    suspend fun setSparkPlugs(id: Long, part: String?, gap: String?)

    @Query("UPDATE vehicles SET batteryGroup = :group, batteryCca = :cca WHERE id = :id")
    suspend fun setBattery(id: Long, group: String?, cca: Int?)

    @Query("UPDATE vehicles SET bulbLow = :low, bulbHigh = :high, bulbFog = :fog WHERE id = :id")
    suspend fun setBulbs(id: Long, low: String?, high: String?, fog: String?)

    @Query("UPDATE vehicles SET wiperDriverIn = :driver, wiperPassengerIn = :passenger, wiperRearIn = :rear, wiperBlades = :note WHERE id = :id")
    suspend fun setWipers(id: Long, driver: Int?, passenger: Int?, rear: Int?, note: String?)

    /** [toCheck] is the TakesItem names still tagged DOUBLE-CHECK, comma-separated; null for none. */
    @Query("UPDATE vehicles SET takesKnownList = :list, takesToCheck = :toCheck WHERE id = :id")
    suspend fun setTakesKnown(id: Long, list: String?, toCheck: String?)

    @Query("UPDATE vehicles SET takesToCheck = :toCheck WHERE id = :id")
    suspend fun setTakesToCheck(id: Long, toCheck: String?)

    /**
     * Writes [items] of [takes] (rows of "What it takes" filled from the bundled list [list]) and
     * records them as still to check, all at once. Only those rows are written, each whole.
     */
    @Transaction
    suspend fun fillTakes(id: Long, takes: WhatItTakes, items: List<TakesItem>, list: String, toCheck: String?) {
        items.forEach { setTakes(id, takes, it) }
        setTakesKnown(id, list, toCheck)
    }

    /**
     * Writes [item]'s row of [takes], whole: the one writer behind every editor and the bundled lists. A unit
     * goes only with its figure, and a rear tire size only with a front one, whatever [takes] holds.
     */
    suspend fun setTakes(id: Long, takes: WhatItTakes, item: TakesItem) {
        when (item) {
            TakesItem.OIL -> setOil(id, takes.oilGrade, takes.oilApproval, takes.oilCapacity, takes.oilCapacityUnit?.name.takeIf { takes.oilCapacity != null }, takes.oilFilter)
            TakesItem.TIRES -> {
                val pressures = takes.tirePressureFront != null || takes.tirePressureRear != null || takes.tirePressureSpare != null
                setTires(
                    id, takes.tireSize, takes.tireSizeRear.takeIf { takes.tireSize != null },
                    takes.tirePressureFront, takes.tirePressureRear, takes.tirePressureSpare, takes.tirePressureUnit?.name.takeIf { pressures },
                )
            }
            TakesItem.WIPERS -> setWipers(id, takes.wiperDriver, takes.wiperPassenger, takes.wiperRear, takes.wiperNote)
            TakesItem.TRANSMISSION -> setTransmissionFluid(id, takes.transmissionFluid)
            TakesItem.DIFFERENTIAL -> setDifferentialOil(id, takes.differentialOil)
            TakesItem.TRANSFER_CASE -> setTransferCaseOil(id, takes.transferCaseOil)
            TakesItem.COOLANT -> setCoolant(id, takes.coolant)
            TakesItem.BRAKE_FLUID -> setBrakeFluid(id, takes.brakeFluid)
            TakesItem.AIR_FILTERS -> setAirFilters(id, takes.engineAirFilter, takes.cabinAirFilter)
            TakesItem.SPARK_PLUGS -> setSparkPlugs(id, takes.sparkPlug, takes.sparkPlugGap)
            TakesItem.BATTERY -> setBattery(id, takes.batteryGroup, takes.batteryCca)
            TakesItem.BULBS -> setBulbs(id, takes.bulbLow, takes.bulbHigh, takes.bulbFog)
        }
    }

    @Query("UPDATE vehicles SET photoFile = :fileName WHERE id = :id")
    suspend fun setPhotoFile(id: Long, fileName: String?)

    @Query("UPDATE vehicles SET odometerOffset = :offset, clusterSwappedOn = :on, clusterStartReading = :startReading WHERE id = :id")
    suspend fun writeClusterSwap(id: Long, offset: Int, on: LocalDate?, startReading: Int?)

    @Query("UPDATE schedule_items SET snoozedUntilOdometer = NULL, snoozedUntilDate = NULL WHERE vehicleId = :vehicleId AND snoozedUntilOdometer IS NOT NULL")
    suspend fun clearMileageSnoozes(vehicleId: Long)

    /**
     * Sets, corrects or (with [on] null) removes the cluster replacement. A snooze that ends at an
     * odometer reading was worked out on the old footing and would end at the wrong point, so those go.
     */
    @Transaction
    suspend fun setClusterSwap(id: Long, offset: Int, on: LocalDate?, startReading: Int?) {
        writeClusterSwap(id, offset, on, startReading)
        clearMileageSnoozes(id)
    }

    @Insert suspend fun insert(vehicle: VehicleEntity): Long

    @Insert suspend fun insertReading(reading: OdometerReadingEntity): Long

    /** A new vehicle and its first reading, if one was given, dated the day it was added: both or neither. */
    @Transaction
    suspend fun add(vehicle: VehicleEntity, firstReading: Int?): Long {
        val id = insert(vehicle)
        firstReading?.let { insertReading(OdometerReadingEntity(vehicleId = id, date = vehicle.createdOn, odometer = it)) }
        return id
    }

    /** How many of the rows Delete vehicle lists [delete] would cascade to (#624); `DataWipe.whatGoes` answers with it. */
    @Query(
        "SELECT (SELECT COUNT(*) FROM service_records WHERE vehicleId = :vehicleId) AS records, " +
            "(SELECT COUNT(*) FROM photos WHERE recordId IN (SELECT id FROM service_records WHERE vehicleId = :vehicleId)) AS photos, " +
            "(SELECT COUNT(*) FROM schedule_items WHERE vehicleId = :vehicleId) AS scheduleItems, " +
            "(SELECT COUNT(*) FROM torque_specs WHERE vehicleId = :vehicleId) AS torqueSpecs, " +
            "(SELECT COUNT(*) FROM recalls WHERE vehicleId = :vehicleId) AS recalls, " +
            "(SELECT COUNT(*) FROM odometer_readings WHERE vehicleId = :vehicleId) AS mileageReadings, " +
            "(SELECT COUNT(*) FROM documents WHERE vehicleId = :vehicleId) AS documents, " +
            "(SELECT COUNT(*) FROM milestones WHERE vehicleId = :vehicleId) AS milestones, " +
            "(SELECT COUNT(*) FROM shop_recommendations WHERE vehicleId = :vehicleId) AS shopRecommendations, " +
            "(SELECT COUNT(*) FROM recall_names WHERE vehicleId = :vehicleId) AS recallNames",
    )
    suspend fun rowCounts(vehicleId: Long): VehicleRowCounts

    /** Cascades to every row that names the vehicle; its files are `DataWipe.deleteVehicle`'s to delete. */
    @Delete suspend fun delete(vehicle: VehicleEntity)
}

@Dao
interface ServiceDao {
    /** How many records [clearRecords] with [all] would delete: every one, or only the imported. */
    @Query("SELECT COUNT(*) FROM service_records WHERE vehicleId = :vehicleId AND (imported = 1 OR :all)")
    suspend fun countRecords(vehicleId: Long, all: Boolean): Int

    @Query("SELECT p.fileName FROM photos p JOIN service_records r ON p.recordId = r.id WHERE r.vehicleId = :vehicleId AND (r.imported = 1 OR :all)")
    suspend fun photoFilesOf(vehicleId: Long, all: Boolean): List<String>

    /** Lines and photo rows cascade; a recall it was the work for keeps its done mark. */
    @Query("DELETE FROM service_records WHERE vehicleId = :vehicleId AND (imported = 1 OR :all)")
    suspend fun clearRecords(vehicleId: Long, all: Boolean): Int
    @Transaction
    @Query("SELECT * FROM service_records WHERE vehicleId = :vehicleId ORDER BY date DESC, odometer DESC")
    fun observeRecords(vehicleId: Long): Flow<List<ServiceRecordWithItems>>

    /** Every vehicle's records, for screens that summarise the whole garage. */
    @Transaction
    @Query("SELECT * FROM service_records")
    fun observeAllRecords(): Flow<List<ServiceRecordWithItems>>

    /** Every shop named on a record of any vehicle, for Log service's suggestions. */
    @Query("SELECT shopName AS name, date, id FROM service_records WHERE shopName IS NOT NULL")
    fun observeShops(): Flow<List<ShopRow>>

    @Transaction
    @Query("SELECT * FROM service_records WHERE id = :id")
    fun observeRecord(id: Long): Flow<ServiceRecordWithItems?>

    @Transaction
    @Query("SELECT * FROM service_records WHERE id = :id")
    suspend fun record(id: Long): ServiceRecordWithItems?

    @Transaction
    @Query("SELECT * FROM service_records WHERE vehicleId = :vehicleId")
    suspend fun recordsFor(vehicleId: Long): List<ServiceRecordWithItems>

    @Insert suspend fun insertRecord(record: ServiceRecordEntity): Long
    @Insert suspend fun insertItems(items: List<ServiceRecordItemEntity>): List<Long>
    @Insert suspend fun insertJob(job: ServiceRecordJobEntity): Long
    @Insert suspend fun insertParts(parts: List<ServiceRecordJobPartEntity>)
    @Update suspend fun updateRecord(record: ServiceRecordEntity)
    @Query("DELETE FROM service_record_items WHERE recordId = :recordId")
    suspend fun clearItems(recordId: Long)
    @Query("DELETE FROM service_record_jobs WHERE recordId = :recordId")
    suspend fun clearJobs(recordId: Long)

    /**
     * [jobs] keep the ids [items] point at them by (`jobId`) only to match them up: each is written under a new
     * id, and its lines follow it. A line pointing at no job given has no price. [parts] (#502) point at their
     * job by `jobId` and at a line by `itemId` the same way: a line's id only matches it up when it isn't 0.
     */
    @Transaction
    suspend fun insertWithItems(
        record: ServiceRecordEntity,
        items: List<ServiceRecordItemEntity>,
        jobs: List<ServiceRecordJobEntity> = emptyList(),
        parts: List<ServiceRecordJobPartEntity> = emptyList(),
    ): Long {
        val id = insertRecord(record)
        insertItemsAndJobs(id, items, jobs, parts)
        return id
    }

    /** Edit = replace the record, its items, its jobs and their parts atomically. Reminders recompute from the log. */
    @Transaction
    suspend fun replaceWithItems(
        record: ServiceRecordEntity,
        items: List<ServiceRecordItemEntity>,
        jobs: List<ServiceRecordJobEntity> = emptyList(),
        parts: List<ServiceRecordJobPartEntity> = emptyList(),
    ) {
        updateRecord(record)
        clearItems(record.id)
        // The jobs' parts go with them (ON DELETE CASCADE).
        clearJobs(record.id)
        insertItemsAndJobs(record.id, items, jobs, parts)
    }

    private suspend fun insertItemsAndJobs(
        recordId: Long,
        items: List<ServiceRecordItemEntity>,
        jobs: List<ServiceRecordJobEntity>,
        parts: List<ServiceRecordJobPartEntity>,
    ) {
        val jobIds = jobs.associate { it.id to insertJob(it.copy(id = 0, recordId = recordId)) }
        val written = insertItems(items.map { it.copy(id = 0, recordId = recordId, jobId = it.jobId?.let(jobIds::get)) })
        val itemIds = items.zip(written).filter { (item, _) -> item.id != 0L }.associate { (item, id) -> item.id to id }
        insertParts(
            parts.mapNotNull { part ->
                // A part whose job wasn't given has nothing to belong to.
                val jobId = jobIds[part.jobId] ?: return@mapNotNull null
                part.copy(id = 0, jobId = jobId, itemId = part.itemId?.let(itemIds::get))
            },
        )
    }

    @Delete suspend fun deleteRecord(record: ServiceRecordEntity)

    /** One more than any visit id in use, on any vehicle, so a new visit never joins an old one. */
    @Query("SELECT COALESCE(MAX(visitId), 0) + 1 FROM service_records")
    suspend fun nextVisitId(): Long

    @Query("UPDATE service_records SET visitId = :visitId WHERE id IN (:ids)")
    suspend fun setVisit(ids: List<Long>, visitId: Long?)

    /** [ids] become one visit, under a new id; `Visits.joined` says which. Nothing else about them changes. */
    @Transaction
    suspend fun link(ids: Collection<Long>) {
        val visit = nextVisitId()
        ids.chunked(IN_LIMIT).forEach { setVisit(it, visit) }
    }

    /** [ids] are in no visit any more; `Visits.unlinked` says which. */
    @Transaction
    suspend fun unlink(ids: Collection<Long>) {
        ids.chunked(IN_LIMIT).forEach { setVisit(it, null) }
    }

    @Insert suspend fun insertPhotos(photos: List<PhotoEntity>)

    @Query("DELETE FROM photos WHERE id IN (:ids)")
    suspend fun deletePhotos(ids: List<Long>)

    @Query("DELETE FROM photos WHERE recordId = :recordId")
    suspend fun clearPhotos(recordId: Long)

    @Query("SELECT COUNT(*) FROM photos WHERE recordId = :recordId")
    suspend fun photoCount(recordId: Long): Int

    @Query("UPDATE service_record_items SET catalogId = :catalogId WHERE id IN (:ids)")
    suspend fun setCatalogId(ids: List<Long>, catalogId: String?)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putRules(rules: List<CatalogRuleEntity>)

    @Query("SELECT * FROM catalog_rules WHERE textKey IN (:keys)")
    suspend fun rulesFor(keys: List<String>): List<CatalogRuleEntity>

    @Query("DELETE FROM catalog_rules WHERE textKey IN (:keys)")
    suspend fun deleteRules(keys: List<String>)

    /**
     * Custom lines filed under catalog lines in bulk (#310), with the rules to remember, in one transaction:
     * [lines] is catalog line -> the lines to file under it. Only the line changes; labels stay as written.
     */
    @Transaction
    suspend fun fileLines(lines: Map<String, List<Long>>, rules: List<CatalogRuleEntity>) {
        lines.forEach { (catalogId, ids) -> ids.chunked(IN_LIMIT).forEach { setCatalogId(it, catalogId) } }
        putRules(rules)
    }

    /** [fileLines] undone: the lines back under Custom, the rules it added gone and those it replaced back. */
    @Transaction
    suspend fun unfileLines(lineIds: List<Long>, addedKeys: List<String>, replaced: List<CatalogRuleEntity>) {
        lineIds.chunked(IN_LIMIT).forEach { setCatalogId(it, null) }
        addedKeys.chunked(IN_LIMIT).forEach { deleteRules(it) }
        putRules(replaced)
    }

    private companion object {
        /** Ids per `IN (…)`, well under SQLite's limit on bound values. */
        const val IN_LIMIT = 500
    }
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedule_items WHERE vehicleId = :vehicleId AND tracked = 1 ORDER BY name")
    fun observeTracked(vehicleId: Long): Flow<List<ScheduleItemEntity>>

    @Query("SELECT * FROM schedule_items WHERE tracked = 1 ORDER BY name")
    fun observeAllTracked(): Flow<List<ScheduleItemEntity>>

    /** Tracked and untracked. */
    @Query("SELECT * FROM schedule_items WHERE vehicleId = :vehicleId ORDER BY name")
    fun observeAll(vehicleId: Long): Flow<List<ScheduleItemEntity>>

    /** Every vehicle's schedule items, tracked or not. */
    @Query("SELECT * FROM schedule_items ORDER BY name")
    fun observeEvery(): Flow<List<ScheduleItemEntity>>

    /** Tracked and untracked. */
    @Query("SELECT * FROM schedule_items WHERE vehicleId = :vehicleId ORDER BY name")
    suspend fun allFor(vehicleId: Long): List<ScheduleItemEntity>

    /** [rule] is a DueRule name; null goes back to the default rule. */
    @Query("UPDATE schedule_items SET ruleOverride = :rule WHERE id = :id")
    suspend fun setRuleOverride(id: Long, rule: String?)

    /** Both null clears the snooze. */
    @Query("UPDATE schedule_items SET snoozedUntilOdometer = :odometer, snoozedUntilDate = :date WHERE id = :id")
    suspend fun setSnooze(id: Long, odometer: Int?, date: LocalDate?)

    @Insert suspend fun insertAll(items: List<ScheduleItemEntity>)

    @Query("UPDATE schedule_items SET tracked = 0 WHERE id IN (:ids)")
    suspend fun stopTracking(ids: List<Long>)

    @Query("UPDATE schedule_items SET tracked = :tracked WHERE id = :id")
    suspend fun setTracked(id: Long, tracked: Boolean)

    @Query("UPDATE schedule_items SET tracked = :tracked WHERE vehicleId = :vehicleId")
    suspend fun setTrackedFor(vehicleId: Long, tracked: Boolean)

    /** On only for items severe use changes, a severe figure or a severe-only job, as `SevereUse.carried` has it (#643); off on every other. */
    @Query(
        "UPDATE schedule_items SET useSevere = (:on AND (severeMiles IS NOT NULL OR severeMonths IS NOT NULL OR severeOnly)) " +
            "WHERE vehicleId = :vehicleId",
    )
    suspend fun setSevereUseFor(vehicleId: Long, on: Boolean)

    /** Only items with an E85 interval: on any other, the switch changes nothing and stays off. */
    @Query("UPDATE schedule_items SET useE85 = :on WHERE vehicleId = :vehicleId AND (e85Miles IS NOT NULL OR e85Months IS NOT NULL)")
    suspend fun setE85UseFor(vehicleId: Long, on: Boolean)

    /** What the item editor saves, and nothing else: a snooze, the template key and the list it came from stay. */
    @Query(
        "UPDATE schedule_items SET name = :name, intervalMiles = :intervalMiles, intervalMonths = :intervalMonths, " +
            "severeMiles = :severeMiles, severeMonths = :severeMonths, useSevere = :useSevere, e85Miles = :e85Miles, " +
            "e85Months = :e85Months, useE85 = :useE85, ruleOverride = :ruleOverride, tracked = :tracked, " +
            "firstMiles = :firstMiles, service = :service WHERE id = :id",
    )
    suspend fun edit(
        id: Long,
        name: String,
        intervalMiles: Int?,
        intervalMonths: Int?,
        severeMiles: Int?,
        severeMonths: Int?,
        useSevere: Boolean,
        e85Miles: Int?,
        e85Months: Int?,
        useE85: Boolean,
        ruleOverride: String?,
        tracked: Boolean,
        firstMiles: Int?,
        service: String?,
    )

    /**
     * What an `interval-schedule` file says of a job, and nothing else (#645): whether it is tracked, a snooze, which
     * interval is in use, its name and the list it came from stay as they are.
     */
    @Query(
        "UPDATE schedule_items SET intervalMiles = :intervalMiles, intervalMonths = :intervalMonths, severeMiles = :severeMiles, " +
            "severeMonths = :severeMonths, ruleOverride = :ruleOverride, service = :service, firstMiles = :firstMiles, " +
            "severeOnly = :severeOnly WHERE id = :id",
    )
    suspend fun setFromFile(
        id: Long,
        intervalMiles: Int?,
        intervalMonths: Int?,
        severeMiles: Int?,
        severeMonths: Int?,
        ruleOverride: String?,
        service: String?,
        firstMiles: Int?,
        severeOnly: Boolean,
    )

    /** Typical items only, and only those no logged line was ever saved against. */
    @Query(
        "DELETE FROM schedule_items WHERE id IN (:ids) AND templateKey IS NOT NULL " +
            "AND id NOT IN (SELECT scheduleItemId FROM service_record_items WHERE scheduleItemId IS NOT NULL)",
    )
    suspend fun removeUnlogged(ids: List<Long>)

    /**
     * A maker's schedule taking over from typical items, whole or not at all. [replaced] are the
     * typical items that are the same jobs as [added]: each is removed, unless a service was logged
     * against it, in which case it stays, untracked, so that record keeps its link.
     */
    @Transaction
    suspend fun applyKnown(added: List<ScheduleItemEntity>, replaced: List<Long>) {
        insertAll(added)
        removeUnlogged(replaced)
        stopTracking(replaced)
    }
}

@Dao
interface OdometerDao {
    @Query("SELECT * FROM odometer_readings WHERE vehicleId = :vehicleId ORDER BY date")
    fun observe(vehicleId: Long): Flow<List<OdometerReadingEntity>>

    @Query("SELECT * FROM odometer_readings ORDER BY date")
    fun observeAll(): Flow<List<OdometerReadingEntity>>

    @Query("SELECT * FROM odometer_readings WHERE vehicleId = :vehicleId ORDER BY date")
    suspend fun readingsFor(vehicleId: Long): List<OdometerReadingEntity>

    @Insert suspend fun insert(reading: OdometerReadingEntity): Long

    @Query("DELETE FROM odometer_readings WHERE id = :id")
    suspend fun delete(id: Long)

    /** Puts a reading back as it was: a deleted one returns under its own id, a corrected one gets its old date and value. */
    @Upsert suspend fun put(reading: OdometerReadingEntity)

    /** Corrects a reading that was typed wrong, or dated wrong. */
    @Query("UPDATE odometer_readings SET date = :date, odometer = :odometer WHERE id = :id")
    suspend fun correct(id: Long, date: LocalDate, odometer: Int)
}

@Dao
interface TorqueDao {
    @Query("SELECT * FROM torque_specs WHERE vehicleId = :vehicleId ORDER BY category, name")
    fun observe(vehicleId: Long): Flow<List<TorqueSpecEntity>>

    @Query("SELECT * FROM torque_specs WHERE vehicleId = :vehicleId")
    suspend fun specsFor(vehicleId: Long): List<TorqueSpecEntity>

    @Insert suspend fun insert(spec: TorqueSpecEntity): Long
    @Insert suspend fun insertAll(specs: List<TorqueSpecEntity>)

    /** What the editor shows, and nothing else: the bundled list a row came from stays with it. */
    @Query(
        "UPDATE torque_specs SET name = :name, category = :category, socketSize = :socketSize, newtonMeters = :newtonMeters, " +
            "source = :source, note = :note WHERE id = :id",
    )
    suspend fun edit(id: Long, name: String, category: String, socketSize: String?, newtonMeters: Double?, source: String, note: String?)

    /** A fastener's setting, from an import file or a bundled list (#645): its name and category, which matched, stay. */
    @Query("UPDATE torque_specs SET socketSize = :socketSize, newtonMeters = :newtonMeters, source = :source, note = :note WHERE id = :id")
    suspend fun setSpec(id: Long, socketSize: String?, newtonMeters: Double?, source: String, note: String?)

    @Query("UPDATE torque_specs SET knownList = :list WHERE id = :id")
    suspend fun setKnownList(id: Long, list: String)

    @Delete suspend fun delete(spec: TorqueSpecEntity)
}

@Dao
interface RecallDao {
    @Query("SELECT * FROM recalls WHERE vehicleId = :vehicleId")
    fun observe(vehicleId: Long): Flow<List<RecallEntity>>

    /** Every vehicle's recalls, for screens that summarise the whole garage. */
    @Query("SELECT * FROM recalls")
    fun observeAll(): Flow<List<RecallEntity>>

    @Query("SELECT * FROM recalls WHERE vehicleId = :vehicleId")
    suspend fun recallsFor(vehicleId: Long): List<RecallEntity>

    @Query("SELECT * FROM recalls WHERE id = :id")
    suspend fun byId(id: Long): RecallEntity?

    @Query("SELECT id FROM recalls WHERE serviceRecordId = :recordId")
    suspend fun idsLinkedTo(recordId: Long): List<Long>

    /** [completedOn] null marks it open again. */
    @Query("UPDATE recalls SET completedOn = :completedOn, serviceRecordId = :recordId WHERE id = :id")
    suspend fun setDone(id: Long, completedOn: LocalDate?, recordId: Long?)

    /** [archivedOn] null moves it back to the open list. */
    @Query("UPDATE recalls SET archivedOn = :archivedOn WHERE id = :id")
    suspend fun setArchived(id: Long, archivedOn: LocalDate?)

    @Query("UPDATE recalls SET serviceRecordId = :recordId WHERE id IN (:ids)")
    suspend fun linkRecord(ids: List<Long>, recordId: Long)

    @Insert suspend fun insertAll(recalls: List<RecallEntity>)
    @Update suspend fun updateAll(recalls: List<RecallEntity>)

    @Query("DELETE FROM recalls WHERE id IN (:ids)")
    suspend fun delete(ids: List<Long>)

    /** One refresh, applied whole or not at all. */
    @Transaction
    suspend fun apply(added: List<RecallEntity>, updated: List<RecallEntity>, withdrawn: List<Long>) {
        insertAll(added)
        updateAll(updated)
        delete(withdrawn)
    }

    /** The other model names the owner ticked for the vehicle's recalls (#460). */
    @Query("SELECT name FROM recall_names WHERE vehicleId = :vehicleId ORDER BY name")
    suspend fun namesFor(vehicleId: Long): List<String>

    @Query("SELECT name FROM recall_names WHERE vehicleId = :vehicleId ORDER BY name")
    fun observeNames(vehicleId: Long): Flow<List<String>>

    @Query("DELETE FROM recall_names WHERE vehicleId = :vehicleId")
    suspend fun clearNames(vehicleId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNames(names: List<RecallNameEntity>)

    /** Replaces the vehicle's ticked names with [names]. */
    @Transaction
    suspend fun setNames(vehicleId: Long, names: List<String>) {
        clearNames(vehicleId)
        insertNames(names.map { RecallNameEntity(vehicleId, it) })
    }
}

@Dao
interface MilestoneDao {
    /** The user's own milestone table, by mileage; empty when they haven't imported one. */
    @Transaction
    @Query("SELECT * FROM milestones WHERE vehicleId = :vehicleId ORDER BY atMiles")
    fun observe(vehicleId: Long): Flow<List<MilestoneWithJobs>>

    @Transaction
    @Query("SELECT * FROM milestones WHERE vehicleId = :vehicleId ORDER BY atMiles")
    suspend fun tableFor(vehicleId: Long): List<MilestoneWithJobs>

    @Insert suspend fun insert(milestone: MilestoneEntity): Long
    @Insert suspend fun insertJobs(jobs: List<MilestoneJobEntity>)

    /** A milestone's own columns, which the editor shows; its vehicle stays. */
    @Query("UPDATE milestones SET atMiles = :atMiles, orMonths = :orMonths WHERE id = :id")
    suspend fun edit(id: Long, atMiles: Int, orMonths: Int?)

    /** What a file says of a milestone it matched by mileage, besides its jobs (#645). */
    @Query("UPDATE milestones SET orMonths = :orMonths WHERE id = :id")
    suspend fun setOrMonths(id: Long, orMonths: Int?)

    @Query("DELETE FROM milestone_jobs WHERE milestoneId = :milestoneId")
    suspend fun clearJobs(milestoneId: Long)

    @Query("DELETE FROM milestones WHERE vehicleId = :vehicleId")
    suspend fun deleteMilestones(vehicleId: Long)

    /** Whether the table repeats is the table's, kept on its vehicle; one column, like every other write to `vehicles`. */
    @Query("UPDATE vehicles SET milestonesRepeatEveryMiles = :everyMiles WHERE id = :vehicleId")
    suspend fun setRepeat(vehicleId: Long, everyMiles: Int?)

    @Query("UPDATE vehicles SET milestonesKnownList = :list WHERE id = :vehicleId")
    suspend fun setKnownList(vehicleId: Long, list: String?)

    @Query("DELETE FROM milestones WHERE id = :milestoneId")
    suspend fun deleteById(milestoneId: Long)

    @Query("SELECT COUNT(*) FROM milestones WHERE vehicleId = :vehicleId")
    suspend fun count(vehicleId: Long): Int

    /**
     * A milestone typed in the app: a new one when [milestone] has no id, otherwise that row with its
     * mileage, months and jobs as they now stand. [jobs] are in the user's order.
     */
    @Transaction
    suspend fun save(milestone: MilestoneEntity, jobs: List<MilestoneJobEntity>) {
        val id = if (milestone.id == 0L) insert(milestone) else milestone.id.also { edit(it, milestone.atMiles, milestone.orMonths) }
        setJobs(id, jobs)
    }

    /** Replaces a milestone's jobs with [jobs], in that order. */
    suspend fun setJobs(milestoneId: Long, jobs: List<MilestoneJobEntity>) {
        clearJobs(milestoneId)
        insertJobs(jobs.mapIndexed { i, job -> job.copy(id = 0, milestoneId = milestoneId, position = i) })
    }

    /** Deletes one milestone. The last one takes the table with it, and so that it repeats. */
    @Transaction
    suspend fun deleteMilestone(vehicleId: Long, milestoneId: Long) {
        deleteById(milestoneId)
        if (count(vehicleId) == 0) forgetTable(vehicleId)
    }

    /** Removes the whole table, and that it repeats; the Milestones screen then goes back to the view built from the schedule. */
    @Transaction
    suspend fun deleteTable(vehicleId: Long) {
        deleteMilestones(vehicleId)
        forgetTable(vehicleId)
    }

    /** What the vehicle keeps about its table, which means nothing once the table is gone: that it repeats, and where it came from. */
    suspend fun forgetTable(vehicleId: Long) {
        setRepeat(vehicleId, null)
        setKnownList(vehicleId, null)
    }

    /**
     * A bundled schedule's table, for a vehicle that has none: the rows, and which list they came from.
     * Does nothing if a table has appeared meanwhile, since a table is never written over by a list.
     */
    @Transaction
    suspend fun addKnown(vehicleId: Long, list: String, table: List<Pair<MilestoneEntity, List<MilestoneJobEntity>>>) {
        if (count(vehicleId) > 0) return
        setRepeat(vehicleId, null)
        table.forEach { (milestone, jobs) -> save(milestone, jobs) }
        setKnownList(vehicleId, list)
    }
}

/** A row's id and one whole-number column of it. */
data class IdValue(val id: Long, val value: Int?)

/**
 * A record with its lines, jobs and their part rows, to be written together; [items] and [parts] point at [jobs]
 * by `jobId` (and [parts] at [items] by `itemId`) as [ServiceDao.insertWithItems] says.
 */
data class RecordRows(
    val record: ServiceRecordEntity,
    val items: List<ServiceRecordItemEntity>,
    val jobs: List<ServiceRecordJobEntity> = emptyList(),
    val parts: List<ServiceRecordJobPartEntity> = emptyList(),
)

/** How many of each row deleting a vehicle takes with it, as Delete vehicle lists them. */
data class VehicleRowCounts(
    val records: Int,
    /** Receipt and parts photos; the vehicle's own photo is `VehicleEntity.photoFile`. */
    val photos: Int,
    val scheduleItems: Int,
    val torqueSpecs: Int,
    val recalls: Int,
    val mileageReadings: Int,
    val documents: Int,
    /** The user's own milestone table (typed, imported or from a maker's list); their jobs go with them. */
    val milestones: Int,
    /** Kept shop recommendations, open and closed (#572). */
    val shopRecommendations: Int,
    /** The model names the owner ticked for recall checks (#460). */
    val recallNames: Int,
)

/** A shop as one record names it. */
data class ShopRow(val name: String, val date: LocalDate, val id: Long)

data class ScheduleDistances(val id: Long, val intervalMiles: Int?, val severeMiles: Int?, val e85Miles: Int?, val snoozedUntilOdometer: Int?, val firstMiles: Int?)

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE vehicleId = :vehicleId")
    fun observe(vehicleId: Long): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun byId(id: Long): DocumentEntity?

    @Query("SELECT * FROM documents WHERE id = :id")
    fun observeOne(id: Long): Flow<DocumentEntity?>

    @Query("SELECT * FROM documents WHERE vehicleId = :vehicleId")
    suspend fun documentsFor(vehicleId: Long): List<DocumentEntity>

    @Insert suspend fun insert(document: DocumentEntity): Long

    @Query("UPDATE documents SET type = :type, name = :name, date = :date, expiresOn = :expiresOn WHERE id = :id")
    suspend fun describe(id: Long, type: String, name: String, date: LocalDate?, expiresOn: LocalDate?)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun delete(id: Long)

    /** Every document file, archived vehicles' included. */
    @Query("SELECT fileName FROM documents")
    suspend fun allFiles(): List<String>

    /**
     * Every encrypted file a row points at, or with [vehicleId] only that vehicle's: receipt and parts photos,
     * vehicle photos and documents, all in `PhotoCrypto.photoDir`. The backup, the restore, the orphan sweep
     * ([allEncryptedFiles]) and Delete vehicle (#624) all go by this one query, so a new kind of file is added
     * here once and none of them can miss it.
     */
    @Query(
        "SELECT fileName FROM photos WHERE :vehicleId IS NULL OR recordId IN (SELECT id FROM service_records WHERE vehicleId = :vehicleId) " +
            "UNION SELECT photoFile FROM vehicles WHERE photoFile IS NOT NULL AND (:vehicleId IS NULL OR id = :vehicleId) " +
            "UNION SELECT fileName FROM documents WHERE :vehicleId IS NULL OR vehicleId = :vehicleId",
    )
    suspend fun encryptedFiles(vehicleId: Long?): List<String>

    /** Every encrypted file a row points at, archived vehicles' included. */
    suspend fun allEncryptedFiles(): List<String> = encryptedFiles(vehicleId = null)
}

/**
 * Changing what a vehicle's odometer counts in. Every distance stored for a vehicle is in its own
 * unit, so the unit can't change without the figures changing with it: [convert] does both in one
 * transaction, once, and nothing else writes `vehicles.distanceUnit` for a vehicle that exists.
 */
@Dao
interface UnitDao {
    @Query("SELECT id, odometer AS value FROM odometer_readings WHERE vehicleId = :vehicleId")
    suspend fun readings(vehicleId: Long): List<IdValue>

    @Query("UPDATE odometer_readings SET odometer = :value WHERE id = :id")
    suspend fun setReading(id: Long, value: Int)

    @Query("SELECT id, odometer AS value FROM service_records WHERE vehicleId = :vehicleId")
    suspend fun records(vehicleId: Long): List<IdValue>

    @Query("UPDATE service_records SET odometer = :value WHERE id = :id")
    suspend fun setRecord(id: Long, value: Int)

    @Query("SELECT id, intervalMiles, severeMiles, e85Miles, snoozedUntilOdometer, firstMiles FROM schedule_items WHERE vehicleId = :vehicleId")
    suspend fun schedule(vehicleId: Long): List<ScheduleDistances>

    @Query("UPDATE schedule_items SET intervalMiles = :interval, severeMiles = :severe, e85Miles = :e85, snoozedUntilOdometer = :snooze, firstMiles = :first WHERE id = :id")
    suspend fun setSchedule(id: Long, interval: Int?, severe: Int?, e85: Int?, snooze: Int?, first: Int?)

    @Query("SELECT id, atMiles AS value FROM milestones WHERE vehicleId = :vehicleId ORDER BY atMiles")
    suspend fun milestones(vehicleId: Long): List<IdValue>

    @Query("UPDATE milestones SET atMiles = :value WHERE id = :id")
    suspend fun setMilestone(id: Long, value: Int)

    @Query("SELECT * FROM vehicles WHERE id = :id")
    suspend fun vehicle(id: Long): VehicleEntity?

    @Query("UPDATE vehicles SET distanceUnit = :unit, odometerOffset = :offset, clusterStartReading = :start, milestonesRepeatEveryMiles = :repeat, ownOilMiles = :ownOil WHERE id = :id")
    suspend fun setVehicle(id: Long, unit: String, offset: Int, start: Int?, repeat: Int?, ownOil: Int?)

    /**
     * Puts the vehicle and everything stored for it into [to]. Measurements (readings, snooze points,
     * the cluster offset) are converted exactly; schedule figures (intervals, milestones, how a
     * milestone table repeats, the owner's own oil change interval) the way a manual gives them. See DistanceConversion.
     */
    @Transaction
    suspend fun convert(vehicleId: Long, to: DistanceUnit) {
        val vehicle = vehicle(vehicleId) ?: return
        val from = DistanceUnit.of(vehicle.distanceUnit)
        if (from == to) return
        fun measured(value: Int) = DistanceConversion.convert(value, from, to, DistanceKind.MEASURED)
        fun scheduled(value: Int) = DistanceConversion.convert(value, from, to, DistanceKind.SCHEDULED)

        readings(vehicleId).forEach { r -> r.value?.let { setReading(r.id, measured(it)) } }
        records(vehicleId).forEach { r -> r.value?.let { setRecord(r.id, measured(it)) } }
        schedule(vehicleId).forEach { s ->
            setSchedule(s.id, s.intervalMiles?.let(::scheduled), s.severeMiles?.let(::scheduled), s.e85Miles?.let(::scheduled), s.snoozedUntilOdometer?.let(::measured), s.firstMiles?.let(::scheduled))
        }

        val table = milestones(vehicleId)
        val (moved, repeat) = DistanceConversion.table(table.map { it.value ?: 0 }, vehicle.milestonesRepeatEveryMiles, from, to)
        // One milestone per mileage is enforced row by row, so they are moved in the order that never
        // steps on a row still waiting: from the top when the figures grow, from the bottom when they shrink.
        val order = if (to == DistanceUnit.KILOMETERS) table.indices.reversed() else table.indices
        for (i in order) setMilestone(table[i].id, moved[i])

        setVehicle(vehicleId, to.name, measured(vehicle.odometerOffset), vehicle.clusterStartReading?.let(::measured), repeat, vehicle.ownOilMiles?.let(::scheduled))
    }
}

@Dao
interface CatalogRuleDao {
    @Query("SELECT * FROM catalog_rules ORDER BY text COLLATE NOCASE")
    fun observeAll(): Flow<List<CatalogRuleEntity>>

    @Query("SELECT * FROM catalog_rules ORDER BY id")
    suspend fun all(): List<CatalogRuleEntity>

    /** A rule for wording that already has one takes its place: one rule per wording. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putEntity(rule: CatalogRuleEntity): Long

    suspend fun put(text: String, catalogId: String, today: LocalDate): Long = putEntity(CatalogRule(text, catalogId).toEntity(today))

    /** Editing a rule only changes the line it files its wording under. */
    @Query("UPDATE catalog_rules SET catalogId = :catalogId WHERE id = :id")
    suspend fun setLine(id: Long, catalogId: String)

    /** Changes no record: a rule only ever filed lines as they came in. */
    @Query("DELETE FROM catalog_rules WHERE id = :id")
    suspend fun delete(id: Long)
}

/** A kept recommendation that a newer one from the same shop replaced (#572). */
data class ReplacedLink(val id: Long, val replacedById: Long)

/**
 * Work a shop recommended that the owner kept (#572). Written with its record in `ServiceLogWriter`, which keeps a
 * record, what it kept and what it closed together.
 */
@Dao
interface ShopRecommendationDao {
    @Query(
        "SELECT r.*, s.date AS date, s.shopName AS shopName, s.diy AS diy, d.date AS doneOn FROM shop_recommendations r " +
            "JOIN service_records s ON s.id = r.recordId LEFT JOIN service_records d ON d.id = r.doneByRecordId " +
            "WHERE r.vehicleId = :vehicleId ORDER BY s.date, r.position, r.id",
    )
    fun observe(vehicleId: Long): Flow<List<ShopRecommendationRow>>

    @Query(
        "SELECT r.*, s.date AS date, s.shopName AS shopName, s.diy AS diy, d.date AS doneOn FROM shop_recommendations r " +
            "JOIN service_records s ON s.id = r.recordId LEFT JOIN service_records d ON d.id = r.doneByRecordId " +
            "WHERE r.vehicleId = :vehicleId ORDER BY s.date, r.position, r.id",
    )
    suspend fun all(vehicleId: Long): List<ShopRecommendationRow>

    @Insert suspend fun insert(row: ShopRecommendationEntity): Long

    @Insert suspend fun insertAll(rows: List<ShopRecommendationEntity>)

    @Query("UPDATE shop_recommendations SET replacedById = :by WHERE id = :id")
    suspend fun setReplaced(id: Long, by: Long?)

    @Query("UPDATE shop_recommendations SET doneByRecordId = :recordId WHERE id IN (:ids)")
    suspend fun setDone(ids: List<Long>, recordId: Long?)

    /** Closed by the owner on [on], or open again with null. Logs nothing and moves no reminder. */
    @Query("UPDATE shop_recommendations SET closedOn = :on WHERE id = :id")
    suspend fun setClosed(id: Long, on: LocalDate?)

    @Query("SELECT * FROM shop_recommendations WHERE recordId = :recordId ORDER BY position, id")
    suspend fun keptBy(recordId: Long): List<ShopRecommendationEntity>

    @Query("SELECT id FROM shop_recommendations WHERE id IN (:ids)")
    suspend fun existing(ids: List<Long>): List<Long>

    @Query("SELECT id FROM shop_recommendations WHERE doneByRecordId = :recordId")
    suspend fun doneBy(recordId: Long): List<Long>

    /** Older recommendations that what [recordId] kept replaced. */
    @Query("SELECT id, replacedById FROM shop_recommendations WHERE replacedById IN (SELECT id FROM shop_recommendations WHERE recordId = :recordId)")
    suspend fun replacedBy(recordId: Long): List<ReplacedLink>
}

fun ShopRecommendationRow.toModel(): ShopRecommendation = ShopRecommendation(
    id = row.id,
    recordId = row.recordId,
    date = date,
    shop = shopName.takeIf { !diy },
    item = RecommendedItem(row.wording, row.cents, row.area, row.finding, row.colour?.let { c -> FindingColour.entries.firstOrNull { it.name == c } }),
    line = row.catalogId,
    closedOn = row.closedOn,
    doneBy = row.doneByRecordId,
    doneOn = doneOn,
    replacedBy = row.replacedById,
)

fun CatalogRuleEntity.toRule(): CatalogRule = CatalogRule(text, catalogId)

/** A rule as a new row, keyed on its wording ([CatalogRules.key]). */
fun CatalogRule.toEntity(today: LocalDate): CatalogRuleEntity =
    CatalogRuleEntity(text = text.trim(), textKey = CatalogRules.key(text), catalogId = catalogId, createdOn = today)
