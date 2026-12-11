package com.leilani.bolsillo.feature.movements.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.leilani.bolsillo.feature.categories.data.CategoryEntity
import com.leilani.bolsillo.feature.movements.domain.Movement
import com.leilani.bolsillo.feature.movements.domain.MovementDetail
import com.leilani.bolsillo.feature.movements.domain.MovementSource
import com.leilani.bolsillo.feature.movements.domain.MovementType
import com.leilani.bolsillo.feature.movements.domain.PaymentMethod
import com.leilani.bolsillo.feature.movements.domain.Profile
import java.time.LocalDate
import java.time.LocalTime

@Entity(
    tableName = "movements",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index("date"),
        Index("category_id"),
        Index("profile", "date"),
    ],
)
data class MovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: MovementType,
    @ColumnInfo(name = "amount_cents") val amountCents: Long,
    @ColumnInfo(name = "category_id") val categoryId: Long,
    @ColumnInfo(name = "payment_method") val paymentMethod: PaymentMethod,
    val profile: Profile,
    /** Día local (America/Mexico_City) como epochDay. */
    val date: Long,
    @ColumnInfo(name = "minute_of_day") val minuteOfDay: Int,
    val note: String?,
    val source: MovementSource,
    @ColumnInfo(name = "source_ref_id") val sourceRefId: Long?,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

/** Fila de consulta: movimiento + subcategoría + categoría principal. */
data class MovementDetailRow(
    @Embedded val movement: MovementEntity,
    @ColumnInfo(name = "sub_name") val subName: String,
    @ColumnInfo(name = "parent_id") val parentId: Long,
    @ColumnInfo(name = "parent_name") val parentName: String,
    @ColumnInfo(name = "parent_color") val parentColor: Long,
    @ColumnInfo(name = "sub_color") val color: Long,
    @ColumnInfo(name = "sub_icon") val icon: String,
)

fun MovementEntity.toDomain() = Movement(
    id = id,
    type = type,
    amountCents = amountCents,
    categoryId = categoryId,
    paymentMethod = paymentMethod,
    profile = profile,
    date = LocalDate.ofEpochDay(date),
    time = LocalTime.of(minuteOfDay / 60, minuteOfDay % 60),
    note = note,
    source = source,
    sourceRefId = sourceRefId,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Movement.toEntity() = MovementEntity(
    id = id,
    type = type,
    amountCents = amountCents,
    categoryId = categoryId,
    paymentMethod = paymentMethod,
    profile = profile,
    date = date.toEpochDay(),
    minuteOfDay = time.hour * 60 + time.minute,
    note = note?.trim()?.ifEmpty { null },
    source = source,
    sourceRefId = sourceRefId,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun MovementDetailRow.toDomain() = MovementDetail(
    movement = movement.toDomain(),
    subcategoryName = subName,
    parentId = parentId,
    parentName = parentName,
    parentColor = parentColor,
    color = color,
    icon = icon,
)
