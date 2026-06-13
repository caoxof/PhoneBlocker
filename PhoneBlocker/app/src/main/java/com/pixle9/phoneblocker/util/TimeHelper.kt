package com.pixle9.phoneblocker.util

import java.util.Calendar

object TimeHelper {

    /**
     * 判断当前时间是否在 [start, end] 时段内。
     * 支持跨午夜时段，例如 "22:00" 到 "08:00"。
     * @param start "HH:mm" 格式，例如 "22:00"
     * @param end   "HH:mm" 格式，例如 "08:00"
     */
    fun isNowInRange(start: String, end: String): Boolean {
        val now = Calendar.getInstance()
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val startMinutes = parseMinutes(start)
        val endMinutes = parseMinutes(end)

        return if (startMinutes <= endMinutes) {
            nowMinutes in startMinutes..endMinutes
        } else {
            // 跨午夜：例如 22:00 ~ 08:00
            nowMinutes >= startMinutes || nowMinutes <= endMinutes
        }
    }

    private fun parseMinutes(time: String): Int {
        val parts = time.split(":")
        return parts[0].toInt() * 60 + parts[1].toInt()
    }
}
