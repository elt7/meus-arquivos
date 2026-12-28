package com.elt7.meusarquivos.util

import com.elt7.meusarquivos.model.ClipboardMode
import com.elt7.meusarquivos.model.ClipboardState

object ClipboardStore {
    @Volatile
    var state: ClipboardState? = null
        private set

    fun set(mode: ClipboardMode, paths: List<String>) {
        state = ClipboardState(mode, paths)
    }

    fun clear() {
        state = null
    }

    fun isActive(): Boolean = state != null && state!!.paths.isNotEmpty()
}
