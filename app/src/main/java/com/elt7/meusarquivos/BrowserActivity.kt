package com.elt7.meusarquivos

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.elt7.meusarquivos.databinding.ActivityBrowserBinding
import com.elt7.meusarquivos.databinding.DialogInputBinding
import com.elt7.meusarquivos.fs.ConflictNamer
import com.elt7.meusarquivos.fs.DateFormatter
import com.elt7.meusarquivos.fs.FileOps
import com.elt7.meusarquivos.fs.FileSorter
import com.elt7.meusarquivos.fs.Hashing
import com.elt7.meusarquivos.fs.MimeTypes
import com.elt7.meusarquivos.fs.SizeFormatter
import com.elt7.meusarquivos.fs.StorageScanner
import com.elt7.meusarquivos.fs.ZipHelper
import com.elt7.meusarquivos.model.Category
import com.elt7.meusarquivos.model.ClipboardMode
import com.elt7.meusarquivos.model.FileItem
import com.elt7.meusarquivos.ui.BreadcrumbAdapter
import com.elt7.meusarquivos.ui.FileAdapter
import com.elt7.meusarquivos.ui.FileIcons
import com.elt7.meusarquivos.ui.Menus
import com.elt7.meusarquivos.util.ClipboardStore
import com.elt7.meusarquivos.util.FileOpener
import com.elt7.meusarquivos.util.Permissions
import com.elt7.meusarquivos.util.Prefs
import com.elt7.meusarquivos.util.StoragePaths
import java.io.File
import java.util.concurrent.Executors

class BrowserActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBrowserBinding
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private lateinit var fileAdapter: FileAdapter
    private lateinit var breadcrumbAdapter: BreadcrumbAdapter
    private lateinit var root: File
    private lateinit var currentDir: File
    private var category: Category? = null
    private var directoryMode: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBrowserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        root = StoragePaths.internalRoot()
        val categoryName = intent.getStringExtra(EXTRA_CATEGORY)
        category = categoryName?.let { runCatching { Category.valueOf(it) }.getOrNull() }
        directoryMode = category == null || category == Category.DOWNLOADS
        val startPath = intent.getStringExtra(EXTRA_PATH)
            ?: if (category == Category.DOWNLOADS) File(root, "Download").absolutePath else root.absolutePath
        currentDir = File(startPath)

        fileAdapter = FileAdapter(
            onClick = { onItemClick(it) },
            onLongClick = { onItemLongClick(it) },
            onSelectionChanged = { updateSelectionBar() },
        )
        breadcrumbAdapter = BreadcrumbAdapter { folder ->
            currentDir = folder
            directoryMode = true
            category = null
            refresh()
        }
        binding.fileList.layoutManager = LinearLayoutManager(this)
        binding.fileList.adapter = fileAdapter
        binding.breadcrumbBar.let {
            // breadcrumbs are inflated manually for simpler horizontal layout
        }
        binding.backButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.browserOverflow.setOnClickListener { showOverflow(it) }
        binding.newFolderFab.setOnClickListener { promptNewFolder() }
        binding.pasteButton.setOnClickListener { pasteClipboard() }
        binding.cancelClipboardButton.setOnClickListener {
            ClipboardStore.clear()
            updateClipboardBanner()
        }
        binding.actionMove.setOnClickListener { startClipboard(ClipboardMode.MOVE) }
        binding.actionCopy.setOnClickListener { startClipboard(ClipboardMode.COPY) }
        binding.actionShare.setOnClickListener {
            FileOpener.share(this, fileAdapter.selectedItems().map { it.file })
        }
        binding.actionDelete.setOnClickListener { confirmDelete() }
        binding.actionMore.setOnClickListener { showMore(it) }

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    fileAdapter.selectionMode -> {
                        fileAdapter.clearSelection()
                        updateSelectionBar()
                    }
                    directoryMode && currentDir.absolutePath != root.absolutePath && category == null -> {
                        currentDir = currentDir.parentFile ?: root
                        refresh()
                    }
                    else -> {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        if (!Permissions.hasStorageAccess(this)) {
            finish()
            return
        }
        refresh()
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdownNow()
    }

    private fun refresh() {
        updateTitle()
        updateBreadcrumbs()
        updateClipboardBanner()
        updateSelectionBar()
        binding.newFolderFab.visibility = if (directoryMode) View.VISIBLE else View.GONE
        val showHidden = Prefs.showHidden(this)
        val sort = Prefs.sortMode(this)
        val dir = currentDir
        val cat = category
        executor.execute {
            val items = if (directoryMode) {
                FileSorter.sort(StorageScanner.listDirectory(dir, showHidden), sort)
            } else if (cat != null) {
                FileSorter.sort(StorageScanner.categoryFiles(root, cat, showHidden), sort)
            } else {
                emptyList()
            }
            mainHandler.post {
                fileAdapter.submit(items)
                binding.emptyLabel.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun updateTitle() {
        binding.browserTitle.text = when {
            !directoryMode && category != null -> getString(FileIcons.categoryTitle(category!!))
            currentDir.absolutePath == root.absolutePath -> getString(R.string.internal_storage)
            else -> currentDir.name
        }
    }

    private fun updateBreadcrumbs() {
        binding.breadcrumbScroll.visibility = if (directoryMode) View.VISIBLE else View.GONE
        if (!directoryMode) return
        val crumbs = StoragePaths.displayPath(root, currentDir, getString(R.string.internal_storage))
        binding.breadcrumbBar.removeAllViews()
        crumbs.forEachIndexed { index, pair ->
            val crumbBinding = com.elt7.meusarquivos.databinding.ItemBreadcrumbBinding.inflate(
                layoutInflater,
                binding.breadcrumbBar,
                true,
            )
            crumbBinding.crumbLabel.text = pair.first
            crumbBinding.crumbChevron.visibility = if (index == crumbs.lastIndex) View.GONE else View.VISIBLE
            crumbBinding.crumbLabel.setOnClickListener {
                currentDir = pair.second
                refresh()
            }
        }
    }

    private fun onItemClick(item: FileItem) {
        if (item.isDirectory) {
            currentDir = item.file
            directoryMode = true
            category = null
            refresh()
        } else {
            FileOpener.open(this, item.file)
        }
    }

    private fun onItemLongClick(item: FileItem) {
        fileAdapter.startSelection(item)
        updateSelectionBar()
    }

    private fun updateSelectionBar() {
        val selecting = fileAdapter.selectionMode
        binding.selectionBar.visibility = if (selecting) View.VISIBLE else View.GONE
        if (selecting) {
            binding.browserTitle.text = getString(R.string.selected_count, fileAdapter.selectedItems().size)
        } else {
            updateTitle()
        }
        binding.newFolderFab.visibility = if (!selecting && directoryMode) View.VISIBLE else View.GONE
    }

    private fun updateClipboardBanner() {
        val state = ClipboardStore.state
        val show = directoryMode && state != null && state.paths.isNotEmpty()
        binding.clipboardBanner.visibility = if (show) View.VISIBLE else View.GONE
        if (state != null) {
            val label = if (state.mode == ClipboardMode.COPY) {
                getString(R.string.clipboard_copy, state.paths.size)
            } else {
                getString(R.string.clipboard_move, state.paths.size)
            }
            binding.clipboardLabel.text = label
        }
    }

    private fun startClipboard(mode: ClipboardMode) {
        val paths = fileAdapter.selectedItems().map { it.path }
        if (paths.isEmpty()) return
        ClipboardStore.set(mode, paths)
        fileAdapter.clearSelection()
        updateSelectionBar()
        updateClipboardBanner()
        if (!directoryMode) {
            Toast.makeText(this, R.string.internal_storage, Toast.LENGTH_SHORT).show()
            startActivity(directoryIntent(this, root.absolutePath))
        }
    }

    private fun pasteClipboard() {
        val state = ClipboardStore.state ?: return
        if (!directoryMode) return
        val dest = currentDir
        executor.execute {
            try {
                state.paths.forEach { path ->
                    val source = File(path)
                    if (!source.exists()) return@forEach
                    if (source.isDirectory && dest.canonicalPath.startsWith(source.canonicalPath + File.separator)) {
                        return@forEach
                    }
                    if (state.mode == ClipboardMode.COPY) {
                        FileOps.copy(source, dest)
                    } else {
                        FileOps.move(source, dest)
                    }
                }
                ClipboardStore.clear()
                mainHandler.post {
                    toastDone()
                    refresh()
                }
            } catch (_: Exception) {
                mainHandler.post { toastFail() }
            }
        }
    }

    private fun confirmDelete() {
        val selected = fileAdapter.selectedItems()
        if (selected.isEmpty()) return
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_body)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                executor.execute {
                    selected.forEach { FileOps.deleteRecursively(it.file) }
                    mainHandler.post {
                        fileAdapter.clearSelection()
                        toastDone()
                        refresh()
                    }
                }
            }
            .show()
    }

    private fun showOverflow(anchor: View) {
        Menus.popup(anchor, R.menu.menu_browser) { id ->
            when {
                id == R.id.menu_hidden -> {
                    Prefs.setShowHidden(this, !Prefs.showHidden(this))
                    refresh()
                    true
                }
                id == R.id.menu_new_folder -> {
                    promptNewFolder()
                    true
                }
                Menus.handleSort(id, this) -> {
                    refresh()
                    true
                }
                Menus.handleTheme(id, this) -> {
                    recreate()
                    true
                }
                else -> false
            }
        }
    }

    private fun showMore(anchor: View) {
        Menus.popup(anchor, R.menu.menu_more) { id ->
            when (id) {
                R.id.more_rename -> {
                    promptRename()
                    true
                }
                R.id.more_compress -> {
                    compressSelected()
                    true
                }
                R.id.more_extract -> {
                    extractSelected()
                    true
                }
                R.id.more_details -> {
                    showDetails()
                    true
                }
                R.id.more_favorite -> {
                    toggleFavorite()
                    true
                }
                R.id.more_open_with -> {
                    val files = fileAdapter.selectedItems().filter { !it.isDirectory }
                    if (files.size == 1) FileOpener.openWith(this, files.first().file)
                    true
                }
                else -> false
            }
        }
    }

    private fun promptNewFolder() {
        if (!directoryMode) return
        promptText(R.string.new_folder, R.string.new_folder_hint, "") { name ->
            if (name.isBlank()) return@promptText
            executor.execute {
                try {
                    FileOps.createFolder(currentDir, name.trim())
                    mainHandler.post { refresh() }
                } catch (_: Exception) {
                    mainHandler.post { toastFail() }
                }
            }
        }
    }

    private fun promptRename() {
        val selected = fileAdapter.selectedItems()
        if (selected.size != 1) {
            Toast.makeText(this, R.string.rename_one_item, Toast.LENGTH_SHORT).show()
            return
        }
        val item = selected.first()
        promptText(R.string.rename, R.string.rename_hint, item.name) { name ->
            if (name.isBlank() || name == item.name) return@promptText
            executor.execute {
                try {
                    FileOps.rename(item.file, name.trim())
                    mainHandler.post {
                        fileAdapter.clearSelection()
                        refresh()
                    }
                } catch (_: Exception) {
                    mainHandler.post { toastFail() }
                }
            }
        }
    }

    private fun promptText(title: Int, hint: Int, initial: String, onOk: (String) -> Unit) {
        val dialogBinding = DialogInputBinding.inflate(layoutInflater)
        dialogBinding.dialogInput.setHint(hint)
        dialogBinding.dialogInput.setText(initial)
        dialogBinding.dialogInput.setSelection(initial.length)
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.ok) { _, _ ->
                onOk(dialogBinding.dialogInput.text?.toString().orEmpty())
            }
            .show()
    }

    private fun compressSelected() {
        val selected = fileAdapter.selectedItems()
        if (selected.isEmpty()) return
        val destDir = if (directoryMode) currentDir else selected.first().file.parentFile ?: root
        val baseName = if (selected.size == 1) selected.first().name + ".zip" else "arquivos.zip"
        executor.execute {
            try {
                val zip = ConflictNamer.uniqueFile(destDir, baseName)
                ZipHelper.compress(selected.map { it.file }, zip)
                mainHandler.post {
                    fileAdapter.clearSelection()
                    toastDone()
                    refresh()
                }
            } catch (_: Exception) {
                mainHandler.post { toastFail() }
            }
        }
    }

    private fun extractSelected() {
        val selected = fileAdapter.selectedItems()
        val zipItem = selected.singleOrNull()
        if (zipItem == null || zipItem.isDirectory || MimeTypes.extensionOf(zipItem.name) != "zip") {
            Toast.makeText(this, R.string.extract_only_zip, Toast.LENGTH_SHORT).show()
            return
        }
        val parent = zipItem.file.parentFile ?: currentDir
        executor.execute {
            try {
                val folderName = zipItem.name.removeSuffix(".zip").removeSuffix(".ZIP")
                val dest = ConflictNamer.uniqueFile(parent, folderName)
                dest.mkdirs()
                ZipHelper.extract(zipItem.file, dest)
                mainHandler.post {
                    fileAdapter.clearSelection()
                    toastDone()
                    refresh()
                }
            } catch (_: Exception) {
                mainHandler.post { toastFail() }
            }
        }
    }

    private fun showDetails() {
        val selected = fileAdapter.selectedItems()
        if (selected.size != 1) {
            Toast.makeText(this, R.string.rename_one_item, Toast.LENGTH_SHORT).show()
            return
        }
        val item = selected.first()
        val sizeText = if (item.isDirectory) {
            getString(R.string.folder_items, item.file.list()?.size ?: 0)
        } else {
            SizeFormatter.format(item.size)
        }
        val message = StringBuilder()
            .append(getString(R.string.details_path)).append(": ").append(item.path).append('\n')
            .append(getString(R.string.details_size)).append(": ").append(sizeText).append('\n')
            .append(getString(R.string.details_modified)).append(": ").append(DateFormatter.format(item.modified)).append('\n')
            .append(getString(R.string.details_hash)).append(": ")
            .append(if (item.isDirectory) getString(R.string.details_hash_folder) else getString(R.string.details_hash_computing))
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.details)
            .setMessage(message.toString())
            .setPositiveButton(R.string.ok, null)
            .show()
        if (!item.isDirectory) {
            executor.execute {
                val hash = Hashing.sha256(item.file)
                mainHandler.post {
                    if (dialog.isShowing) {
                        dialog.setMessage(
                            StringBuilder()
                                .append(getString(R.string.details_path)).append(": ").append(item.path).append('\n')
                                .append(getString(R.string.details_size)).append(": ").append(sizeText).append('\n')
                                .append(getString(R.string.details_modified)).append(": ").append(DateFormatter.format(item.modified)).append('\n')
                                .append(getString(R.string.details_hash)).append(": ").append(hash)
                                .toString(),
                        )
                    }
                }
            }
        }
    }

    private fun toggleFavorite() {
        val selected = fileAdapter.selectedItems()
        val folder = selected.singleOrNull()?.takeIf { it.isDirectory }?.file
            ?: currentDir.takeIf { directoryMode && selected.isEmpty() }
        if (folder == null || !folder.isDirectory) {
            Toast.makeText(this, R.string.favorite_only_folder, Toast.LENGTH_SHORT).show()
            return
        }
        val now = Prefs.toggleFavorite(this, folder, root)
        Toast.makeText(
            this,
            if (now) R.string.favorite_folder else R.string.unfavorite_folder,
            Toast.LENGTH_SHORT,
        ).show()
        fileAdapter.clearSelection()
        updateSelectionBar()
    }

    private fun toastDone() = Toast.makeText(this, R.string.operation_done, Toast.LENGTH_SHORT).show()
    private fun toastFail() = Toast.makeText(this, R.string.operation_failed, Toast.LENGTH_SHORT).show()

    companion object {
        const val EXTRA_PATH = "path"
        const val EXTRA_CATEGORY = "category"

        fun directoryIntent(context: Context, path: String): Intent {
            return Intent(context, BrowserActivity::class.java).putExtra(EXTRA_PATH, path)
        }

        fun categoryIntent(context: Context, category: String): Intent {
            return Intent(context, BrowserActivity::class.java).putExtra(EXTRA_CATEGORY, category)
        }
    }
}
