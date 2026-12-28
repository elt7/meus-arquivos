package com.elt7.meusarquivos

import android.app.Application
import com.elt7.meusarquivos.util.Prefs

class MeusArquivosApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Prefs.applyTheme(Prefs.themeMode(this))
    }
}
