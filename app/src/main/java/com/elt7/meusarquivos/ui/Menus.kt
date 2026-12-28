package com.elt7.meusarquivos.ui

import android.content.Context
import android.view.Menu
import android.widget.PopupMenu
import com.elt7.meusarquivos.R
import com.elt7.meusarquivos.model.SortMode
import com.elt7.meusarquivos.model.ThemeMode
import com.elt7.meusarquivos.util.Prefs

object Menus {
    fun applyCommonChecks(menu: Menu, context: Context) {
        menu.findItem(R.id.menu_hidden)?.isChecked = Prefs.showHidden(context)
    }

    fun handleTheme(id: Int, context: Context): Boolean {
        val mode = when (id) {
            R.id.theme_system -> ThemeMode.SYSTEM
            R.id.theme_light -> ThemeMode.LIGHT
            R.id.theme_dark -> ThemeMode.DARK
            else -> return false
        }
        Prefs.setThemeMode(context, mode)
        return true
    }

    fun handleSort(id: Int, context: Context): Boolean {
        val mode = when (id) {
            R.id.sort_name_asc -> SortMode.NAME_ASC
            R.id.sort_name_desc -> SortMode.NAME_DESC
            R.id.sort_date_newest -> SortMode.DATE_NEWEST
            R.id.sort_date_oldest -> SortMode.DATE_OLDEST
            R.id.sort_size_largest -> SortMode.SIZE_LARGEST
            R.id.sort_size_smallest -> SortMode.SIZE_SMALLEST
            else -> return false
        }
        Prefs.setSortMode(context, mode)
        return true
    }

    fun popup(anchor: android.view.View, menuRes: Int, onItem: (Int) -> Boolean): PopupMenu {
        val popup = PopupMenu(anchor.context, anchor)
        popup.menuInflater.inflate(menuRes, popup.menu)
        applyCommonChecks(popup.menu, anchor.context)
        popup.setOnMenuItemClickListener { onItem(it.itemId) }
        popup.show()
        return popup
    }
}
