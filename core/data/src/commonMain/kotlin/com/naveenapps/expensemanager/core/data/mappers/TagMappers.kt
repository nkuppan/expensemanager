package com.naveenapps.expensemanager.core.data.mappers

import com.naveenapps.expensemanager.core.database.entity.TagEntity
import com.naveenapps.expensemanager.core.model.Tag

fun Tag.toEntityModel(): TagEntity = TagEntity(
    id = id,
    name = name,
    createdOn = createdOn,
    updatedOn = updatedOn,
)

fun TagEntity.toDomainModel(): Tag = Tag(
    id = id,
    name = name,
    createdOn = createdOn,
    updatedOn = updatedOn,
)
