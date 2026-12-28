package com.elt7.meusarquivos

import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.elt7.meusarquivos.databinding.ActivityMainBinding
import com.elt7.meusarquivos.fs.FileSorter
import com.elt7.meusarquivos.fs.SizeFormatter
import com.elt7.meusarquivos.fs.StorageScanner
import com.elt7.meusarquivos.model.Category
import com.elt7.meusarquivos.model.FileItem
import com.elt7.meusarquivos.ui.CategoryAdapter
import com.elt7.meusarquivos.ui.FavoriteAdapter
import com.elt7.meusarquivos.ui.FileAdapter
import com.elt7.meusarquivos.ui.Menus
import com.elt7.meusarquivos.util.FileOpener
import com.elt7.meusarquivos.util.Permissions
import com.elt7.meusarquivos.util.Prefs
import com.elt7.meusarquivos.util.StoragePaths
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val scanGeneration = AtomicInteger(0)
    private lateinit var recentAdapter: FileAdapter
    private lateinit var searchAdapter: FileAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var favoriteAdapter: FavoriteAdapter
    private val searchRunnable = Runnable { runSearch() }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { refreshHome() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recentAdapter = FileAdapter(
            onClick = { openItem(it) },
            onLongClick = { openItem(it) },
        )
        searchAdapter = FileAdapter(
            onClick = { openItem(it) },
            onLongClick = { openItem(it) },
        )
        categoryAdapter = CategoryAdapter { openCategory(it) }
        favoriteAdapter = FavoriteAdapter { folder ->
            startActivity(BrowserActivity.directoryIntent(this, folder.absolutePath))
        }

        binding.recentList.layoutManager = LinearLayoutManager(this)
        binding.recentList.adapter = recentAdapter
        binding.searchResults.layoutManager = LinearLayoutManager(this)
        binding.searchResults.adapter = searchAdapter
        binding.categoryGrid.layoutManager = GridLayoutManager(this, 4)
        binding.categoryGrid.adapter = categoryAdapter
        binding.favoritesList.layoutManager = LinearLayoutManager(this)
        binding.favoritesList.adapter = favoriteAdapter

        binding.homeOverflow.setOnClickListener { anchor ->
            Menus.popup(anchor, R.menu.menu_home) { id ->
                when {
                    id == R.id.menu_hidden -> {
                        Prefs.setShowHidden(this, !Prefs.showHidden(this))
                        refreshHome()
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

        binding.permissionButton.setOnClickListener { requestStorageAccess() }
        binding.storageCard.setOnClickListener {
            if (Permissions.hasStorageAccess(this)) {
                startActivity(
                    BrowserActivity.directoryIntent(this, StoragePaths.internalRoot().absolutePath),
                )
            } else {
                requestStorageAccess()
            }
        }

        binding.searchCancel.setOnClickListener { cancelSearch() }
        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearch()
                true
            } else {
                false
            }
        }
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString().orEmpty()
                binding.searchCancel.visibility = if (query.isEmpty()) View.GONE else View.VISIBLE
                mainHandler.removeCallbacks(searchRunnable)
                if (query.isBlank()) {
                    hideSearchResults()
                } else {
                    binding.searchResultsPanel.visibility = View.VISIBLE
                    mainHandler.postDelayed(searchRunnable, 220)
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        refreshHome()
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdownNow()
    }

    private fun refreshHome() {
        val granted = Permissions.hasStorageAccess(this)
        binding.permissionCard.visibility = if (granted) View.GONE else View.VISIBLE
        binding.recentCard.visibility = if (granted) View.VISIBLE else View.GONE
        binding.categoriesCard.visibility = if (granted) View.VISIBLE else View.GONE
        binding.storageCard.visibility = if (granted) View.VISIBLE else View.GONE
        binding.favoritesCard.visibility = if (granted) View.VISIBLE else View.GONE
        bindStorage()
        if (!granted) return

        val root = StoragePaths.internalRoot()
        val showHidden = Prefs.showHidden(this)
        val generation = scanGeneration.incrementAndGet()
        executor.execute {
            val recents = StorageScanner.recentFiles(root, showHidden)
            val counts = StorageScanner.categoryCounts(root, showHidden)
            val favorites = Prefs.favorites(this, root)
            mainHandler.post {
                if (generation != scanGeneration.get()) return@post
                recentAdapter.submit(recents)
                binding.recentEmpty.visibility = if (recents.isEmpty()) View.VISIBLE else View.GONE
                categoryAdapter.submitCounts(counts)
                favoriteAdapter.submit(favorites)
                binding.favoritesEmpty.visibility = if (favorites.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun bindStorage() {
        val stats = StoragePaths.stats()
        binding.storageUsage.text = getString(
            R.string.storage_usage,
            SizeFormatter.formatGb(stats.usedBytes),
            SizeFormatter.formatGb(stats.totalBytes),
            SizeFormatter.formatGb(stats.freeBytes),
        )
        binding.storageProgress.progress = (stats.usedRatio * 1000).toInt().coerceIn(0, 1000)
    }

    private fun requestStorageAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            startActivity(Permissions.manageAllFilesIntent(this))
        } else {
            permissionLauncher.launch(Permissions.runtimePermissions())
        }
    }

    private fun openCategory(category: Category) {
        if (category == Category.DOWNLOADS) {
            val download = StoragePaths.internalRoot().resolve("Download")
            startActivity(BrowserActivity.directoryIntent(this, download.absolutePath))
        } else {
            startActivity(BrowserActivity.categoryIntent(this, category.name))
        }
    }

    private fun openItem(item: FileItem) {
        if (item.isDirectory) {
            startActivity(BrowserActivity.directoryIntent(this, item.path))
        } else {
            FileOpener.open(this, item.file)
        }
    }

    private fun runSearch() {
        if (!Permissions.hasStorageAccess(this)) {
            requestStorageAccess()
            return
        }
        val query = binding.searchInput.text?.toString().orEmpty()
        if (query.isBlank()) {
            hideSearchResults()
            return
        }
        val generation = scanGeneration.incrementAndGet()
        val root = StoragePaths.internalRoot()
        val showHidden = Prefs.showHidden(this)
        executor.execute {
            val results = FileSorter.sort(
                StorageScanner.search(root, query, showHidden),
                Prefs.sortMode(this),
            )
            mainHandler.post {
                if (generation != scanGeneration.get()) return@post
                searchAdapter.submit(results)
                binding.searchEmpty.visibility = if (results.isEmpty()) View.VISIBLE else View.GONE
                binding.searchResultsPanel.visibility = View.VISIBLE
            }
        }
    }

    private fun cancelSearch() {
        binding.searchInput.setText("")
        hideSearchResults()
        binding.searchInput.clearFocus()
        val imm = getSystemService(InputMethodManager::class.java)
        imm.hideSoftInputFromWindow(binding.searchInput.windowToken, 0)
    }

    private fun hideSearchResults() {
        binding.searchResultsPanel.visibility = View.GONE
        searchAdapter.submit(emptyList())
        binding.searchEmpty.visibility = View.GONE
    }
}
