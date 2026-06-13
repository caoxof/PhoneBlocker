package com.pixle9.phoneblocker.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromRuleType(value: RuleType): String = value.name

    @TypeConverter
    fun toRuleType(value: String): RuleType = RuleType.valueOf(value)

    @TypeConverter
    fun fromBlockAction(value: BlockAction): String = value.name

    @TypeConverter
    fun toBlockAction(value: String): BlockAction = BlockAction.valueOf(value)
}
