package com.andersonps.cashly.data.mapper

import com.andersonps.cashly.data.local.entity.CategoryEntity
import com.andersonps.cashly.domain.model.Category

fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        icon = icon,
        color = color,
        type = type,
        monthlyBudget = monthlyBudget,
        isDefault = isDefault,
        subcategory = subcategory
    )
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name,
        icon = icon,
        color = color,
        type = type,
        monthlyBudget = monthlyBudget,
        isDefault = isDefault,
        subcategory = subcategory
    )
}
