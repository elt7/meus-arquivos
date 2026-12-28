package com.elt7.meusarquivos.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.elt7.meusarquivos.model.SortMode
import com.elt7.meusarquivos.model.ThemeMode
import java.io.File

object Prefs {
    private const val NAME = "meus_arquivos"
    private const val KEY_SORT = "sort"
    private const val KEY_HIDDEN = "show_hidden"
    private const val KEY_THEME = "theme"
    private const val KEY_FAVORITES = "favorites"

    private fun prefs(context: Context) =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun sortMode(context: Context): SortMode {
        val raw = prefs(context).getString(KEY_SORT, SortMode.NAME_ASC.name)
        return runCatching { SortMode.valueOf(raw ?: SortMode.NAME_ASC.name) }
            .getOrDefault(SortMode.NAME_ASC)
    }

    fun setSortMode(context: Context, mode: SortMode) {
        prefs(context).edit().putString(KEY_SORT, mode.name).apply()
    }

    fun showHidden(context: Context): Boolean =
        prefs(context).getBoolean(KEY_HIDDEN, false)

    fun setShowHidden(context: Context, show: Boolean) {
        prefs(context).edit().putBoolean(KEY_HIDDEN, show).apply()
    }

    fun themeMode(context: Context): ThemeMode {
        val raw = prefs(context).getString(KEY_THEME, ThemeMode.SYSTEM.name)
        return runCatching { ThemeMode.valueOf(raw ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        prefs(context).edit().putString(KEY_THEME, mode.name).apply()
        applyTheme(mode)
    }

    fun applyTheme(mode: ThemeMode) {
        val night = when (mode) {
            ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
        }
        AppCompatDelegate.setDefaultNightMode(night)
    }

    fun favorites(context: Context, storageRoot: File): List<File> {
        val stored = prefs(context).getStringSet(KEY_FAVORITES, null)
        val paths = stored?.toList() ?: defaultFavorites(storageRoot).map { it.absolutePath }
        return paths.map { File(it) }.filter { it.isDirectory }
    }

    fun isFavorite(context: Context, folder: File, storageRoot: File): Boolean {
        return favorites(context, storageRoot).any { it.absolutePath == folder.absolutePath }
    }

    fun toggleFavorite(context: Context, folder: File, storageRoot: File): Boolean {
        val current = favorites(context, storageRoot).map { it.absolutePath }.toMutableSet()
        val path = folder.absolutePath
        val nowFavorite = if (current.contains(path)) {
            current.remove(path)
            false
        } else {
            current.add(path)
            true
        }
        prefs(context).edit().putStringSet(KEY_FAVORITES, current).apply()
        return nowFavorite
    }

    private fun defaultFavorites(root: File): List<File> {
        return listOf("Download", "DCIM", "Documents", "Pictures", "Music", "Movies")
            .map { File(root, it) }
            .filter { it.isDirectory }
    }
}
