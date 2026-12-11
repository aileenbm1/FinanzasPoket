package com.leilani.bolsillo.feature.categories.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.leilani.bolsillo.feature.categories.domain.Category
import com.leilani.bolsillo.feature.movements.domain.MovementType

@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["parent_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index("parent_id"),
        Index("type", "sort_order"),
        Index(value = ["system_key"], unique = true),
    ],
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "parent_id") val parentId: Long?,
    val type: MovementType,
    val name: String,
    val color: Long?,
    val icon: String,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
    @ColumnInfo(name = "system_key") val systemKey: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = 0,
)

fun CategoryEntity.toDomain() = Category(id, parentId, type, name, color, icon, sortOrder, systemKey)

fun Category.toEntity(createdAt: Long = 0) =
    CategoryEntity(id, parentId, type, name, color, icon, sortOrder, systemKey, createdAt)
