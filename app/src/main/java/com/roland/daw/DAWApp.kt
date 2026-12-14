package com.roland.daw

import android.app.Application

class DAWApp : Application() {
    companion object {
        lateinit var instance: DAWApp
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
