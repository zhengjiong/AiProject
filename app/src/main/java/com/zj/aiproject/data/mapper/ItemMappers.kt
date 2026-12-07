package com.zj.aiproject.data.mapper

import com.zj.aiproject.data.db.ItemEntity
import com.zj.aiproject.data.remote.ItemRemoteDataSource.ItemDto
import com.zj.aiproject.domain.model.Item
import com.zj.aiproject.domain.model.Status

/**
 * Mapper（data 层）——写成扩展函数，放在数据模型附近。
 * Entity/Dto 与领域模型互转，UI 层永远不接触 Entity/Dto。
 */

fun ItemEntity.toDomain() = Item(
    id = id,
    title = title,
    description = description,
    tags = tags.split("|").filter { it.isNotBlank() },
    status = Status.valueOf(status),
    category = category
)

fun Item.toEntity() = ItemEntity(
    id = id,
    title = title,
    description = description,
    tags = tags.joinToString("|"),
    status = status.name,
    category = category
)

fun ItemDto.toEntity() = ItemEntity(
    id = id,
    title = title,
    description = description,
    tags = tags.joinToString("|"),
    status = status,
    category = category
)
