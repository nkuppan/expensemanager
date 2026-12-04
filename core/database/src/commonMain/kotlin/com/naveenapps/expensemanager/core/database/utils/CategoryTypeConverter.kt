package com.naveenapps.expensemanager.core.database.utils

import androidx.room3.ColumnTypeConverter
import com.naveenapps.expensemanager.core.model.CategoryType

object CategoryTypeConverter {

    @ColumnTypeConverter
    fun ordinalToCategoryType(value: Int?): CategoryType? = value?.let { CategoryType.entries[value] }

    @ColumnTypeConverter
    fun categoryTypeToOrdinal(categoryType: CategoryType?): Int? = categoryType?.ordinal
}
