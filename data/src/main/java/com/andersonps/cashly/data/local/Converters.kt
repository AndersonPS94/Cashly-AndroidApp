package com.andersonps.cashly.data.local

import androidx.room.TypeConverter
import com.andersonps.cashly.domain.model.RecurrenceInterval
import com.andersonps.cashly.domain.model.TransactionType
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class Converters {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    @TypeConverter
    fun fromTimestamp(value: String?): LocalDateTime? {
        return value?.let { LocalDateTime.parse(it, formatter) }
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDateTime?): String? {
        return date?.format(formatter)
    }

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String {
        return value.name
    }

    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return TransactionType.valueOf(value)
    }

    @TypeConverter
    fun fromRecurrenceInterval(value: RecurrenceInterval): String {
        return value.name
    }

    @TypeConverter
    fun toRecurrenceInterval(value: String): RecurrenceInterval {
        return RecurrenceInterval.valueOf(value)
    }
}
