package com.uth.todo.data

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

/** Gom Analytics + Crashlytics vào một chỗ để các nơi khác gọi cho gọn */
object AppAnalytics {
    private var analytics: FirebaseAnalytics? = null

    fun init(context: Context) {
        analytics = FirebaseAnalytics.getInstance(context.applicationContext)
    }

    /** Ghi một sự kiện, kèm tham số tùy chọn (key to value) */
    fun log(name: String, vararg params: Pair<String, String>) {
        val bundle = Bundle()
        params.forEach { (k, v) -> bundle.putString(k, v) }
        analytics?.logEvent(name, bundle)
    }

    fun screen(name: String) =
        log(FirebaseAnalytics.Event.SCREEN_VIEW, FirebaseAnalytics.Param.SCREEN_NAME to name)

    /** Gắn uid cho cả Analytics và Crashlytics (null khi đăng xuất) */
    fun setUser(uid: String?) {
        analytics?.setUserId(uid)
        FirebaseCrashlytics.getInstance().setUserId(uid ?: "")
    }

    /** Ghi lỗi không gây crash lên Crashlytics */
    fun recordError(e: Throwable) {
        FirebaseCrashlytics.getInstance().recordException(e)
    }
}