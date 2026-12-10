package com.uth.todo.ui.tasks

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object DemoClock {
    /**
     * Dữ liệu mock mang ngày 20/10/2026 nên cố định "hôm nay" cho giống prototype.
     * Muốn dùng ngày thật của máy thì đổi thành: var fixedToday: LocalDate? = null
     */
    var fixedToday: LocalDate? = LocalDate.of(2026, 10, 20)

    fun today(): LocalDate = fixedToday ?: LocalDate.now()
}

/** "2026-10-20" -> "Thứ Ba, 20 tháng 10" */
fun formatDateVi(iso: String): String = try {
    val d = LocalDate.parse(iso)
    val dow = when (d.dayOfWeek) {
        DayOfWeek.MONDAY -> "Thứ Hai"
        DayOfWeek.TUESDAY -> "Thứ Ba"
        DayOfWeek.WEDNESDAY -> "Thứ Tư"
        DayOfWeek.THURSDAY -> "Thứ Năm"
        DayOfWeek.FRIDAY -> "Thứ Sáu"
        DayOfWeek.SATURDAY -> "Thứ Bảy"
        DayOfWeek.SUNDAY -> "Chủ nhật"
    }
    "$dow, ${d.dayOfMonth} tháng ${d.monthValue}"
} catch (e: Exception) {
    iso
}

/** "Hôm nay, 14:00" / "Ngày mai, 21:00" / "Tuần này, 20:00" / "25/10, 08:00" */
fun relativeDateLabel(date: String, time: String, today: LocalDate = DemoClock.today()): String {
    val d = try {
        LocalDate.parse(date)
    } catch (e: Exception) {
        return time
    }
    val diff = ChronoUnit.DAYS.between(today, d)
    val day = when {
        diff == 0L -> "Hôm nay"
        diff == 1L -> "Ngày mai"
        diff in 2L..6L -> "Tuần này"
        else -> "%02d/%02d".format(d.dayOfMonth, d.monthValue)
    }
    return if (time.isBlank()) day else "$day, $time"
}