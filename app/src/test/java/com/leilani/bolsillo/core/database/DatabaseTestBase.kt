package com.leilani.bolsillo.core.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.leilani.bolsillo.core.time.AppClock
import com.leilani.bolsillo.core.time.MEXICO_CITY
import com.leilani.bolsillo.feature.movements.data.MovementEntity
import com.leilani.bolsillo.feature.movements.domain.MovementSource
import com.leilani.bolsillo.feature.movements.domain.MovementType
import com.leilani.bolsillo.feature.movements.domain.PaymentMethod
import com.leilani.bolsillo.feature.movements.domain.Profile
import org.junit.After
import org.junit.Before
import java.time.Clock
import java.time.LocalDate
import java.time.ZonedDateTime

abstract class DatabaseTestBase {
    protected lateinit var db: BolsilloDatabase

    /** "Hoy" fijo para pruebas: 11 dic 2026, 12:00 en CDMX. */
    protected val clock = AppClock(
        Clock.fixed(ZonedDateTime.of(2026, 12, 11, 12, 0, 0, 0, MEXICO_CITY).toInstant(), MEXICO_CITY),
    )

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, BolsilloDatabase::class.java)
            .allowMainThreadQueries()
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) = CategorySeed.insert(db, 0)
            })
            .build()
    }

    @After
    fun closeDb() = db.close()

    protected suspend fun subcategoryId(name: String, type: MovementType = MovementType.EXPENSE): Long =
        db.query("SELECT id FROM categories WHERE name = ? AND type = ? AND parent_id IS NOT NULL", arrayOf(name, type.name))
            .use { c -> check(c.moveToFirst()) { "No existe $name" }; c.getLong(0) }

    protected suspend fun mainId(name: String): Long =
        db.query("SELECT id FROM categories WHERE name = ? AND parent_id IS NULL", arrayOf(name))
            .use { c -> check(c.moveToFirst()) { "No existe $name" }; c.getLong(0) }

    protected fun movement(
        categoryId: Long,
        cents: Long,
        date: LocalDate,
        type: MovementType = MovementType.EXPENSE,
        profile: Profile = Profile.PERSONAL,
        minute: Int = 600,
    ) = MovementEntity(
        type = type, amountCents = cents, categoryId = categoryId, paymentMethod = PaymentMethod.CASH,
        profile = profile, date = date.toEpochDay(), minuteOfDay = minute, note = null,
        source = MovementSource.MANUAL, sourceRefId = null, createdAt = 0, updatedAt = 0,
    )
}
