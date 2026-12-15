package com.phothutaw.nativeapp

import android.app.Application

class PhoThuTawApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Networking singletons (Retrofit, OkHttp) are initialized lazily via object declarations
        // No heavy initialization needed here.
    }
}