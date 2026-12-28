package com.elt7.meusarquivos.ui

import com.elt7.meusarquivos.R
import com.elt7.meusarquivos.fs.FileClassifier
import com.elt7.meusarquivos.model.Category
import com.elt7.meusarquivos.model.FileItem

object FileIcons {
    fun iconFor(item: FileItem): Int {
        if (item.isDirectory) return R.drawable.ic_folder
        return when (FileClassifier.categoryOf(item.name)) {
            Category.IMAGES -> R.drawable.ic_image
            Category.VIDEOS -> R.drawable.ic_video
            Category.AUDIO -> R.drawable.ic_audio
            Category.DOCUMENTS -> R.drawable.ic_document
            Category.APK -> R.drawable.ic_apk
            Category.ARCHIVES -> R.drawable.ic_archive
            else -> R.drawable.ic_file
        }
    }

    fun badgeColor(item: FileItem): Int {
        if (item.isDirectory) return R.color.badge_folder
        return when (FileClassifier.categoryOf(item.name)) {
            Category.IMAGES -> R.color.badge_images
            Category.VIDEOS -> R.color.badge_videos
            Category.AUDIO -> R.color.badge_audio
            Category.DOCUMENTS -> R.color.badge_documents
            Category.APK -> R.color.badge_apk
            Category.ARCHIVES -> R.color.badge_archives
            else -> R.color.badge_folder
        }
    }

    fun categoryIcon(category: Category): Int = when (category) {
        Category.IMAGES -> R.drawable.ic_image
        Category.VIDEOS -> R.drawable.ic_video
        Category.AUDIO -> R.drawable.ic_audio
        Category.DOCUMENTS -> R.drawable.ic_document
        Category.DOWNLOADS -> R.drawable.ic_download
        Category.APK -> R.drawable.ic_apk
        Category.ARCHIVES -> R.drawable.ic_archive
    }

    fun categoryColor(category: Category): Int = when (category) {
        Category.IMAGES -> R.color.badge_images
        Category.VIDEOS -> R.color.badge_videos
        Category.AUDIO -> R.color.badge_audio
        Category.DOCUMENTS -> R.color.badge_documents
        Category.DOWNLOADS -> R.color.badge_downloads
        Category.APK -> R.color.badge_apk
        Category.ARCHIVES -> R.color.badge_archives
    }

    fun categoryTitle(category: Category): Int = when (category) {
        Category.IMAGES -> R.string.category_images
        Category.VIDEOS -> R.string.category_videos
        Category.AUDIO -> R.string.category_audio
        Category.DOCUMENTS -> R.string.category_documents
        Category.DOWNLOADS -> R.string.category_downloads
        Category.APK -> R.string.category_apk
        Category.ARCHIVES -> R.string.category_archives
    }
}
