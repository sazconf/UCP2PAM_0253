// [APP-ENTRY] Custom Application class; creates the single AppContainer when the app process starts.
// KEYWORDS: application, di, appcontainer, singleton
package com.example.ternakku

import android.app.Application
import com.example.ternakku.di.AppContainer

class TernakKuApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
