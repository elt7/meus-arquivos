package com.elt7.meusarquivos.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.elt7.meusarquivos.R
import com.elt7.meusarquivos.databinding.ItemBreadcrumbBinding
import com.elt7.meusarquivos.databinding.ItemCategoryBinding
import com.elt7.meusarquivos.databinding.ItemFileBinding
import com.elt7.meusarquivos.fs.DateFormatter
import com.elt7.meusarquivos.fs.SizeFormatter
import com.elt7.meusarquivos.model.Category
import com.elt7.meusarquivos.model.FileItem
import java.io.File

class FileAdapter(
    private val onClick: (FileItem) -> Unit,
    private val onLongClick: (FileItem) -> Unit,
    private val onSelectionChanged: () -> Unit = {},
) : RecyclerView.Adapter<FileAdapter.Holder>() {
    private val items = mutableListOf<FileItem>()
    private val selected = linkedSetOf<String>()
    var selectionMode: Boolean = false
        private set

    fun submit(list: List<FileItem>) {
        items.clear()
        items.addAll(list)
        selected.retainAll(list.map { it.path }.toSet())
        if (selected.isEmpty()) selectionMode = false
        notifyDataSetChanged()
        onSelectionChanged()
    }

    fun selectedItems(): List<FileItem> = items.filter { selected.contains(it.path) }

    fun clearSelection() {
        selected.clear()
        selectionMode = false
        notifyDataSetChanged()
        onSelectionChanged()
    }

    fun toggle(item: FileItem) {
        if (!selected.add(item.path)) selected.remove(item.path)
        if (selected.isEmpty()) selectionMode = false
        notifyDataSetChanged()
        onSelectionChanged()
    }

    fun startSelection(item: FileItem) {
        selectionMode = true
        selected.add(item.path)
        notifyDataSetChanged()
        onSelectionChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemFileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    inner class Holder(private val binding: ItemFileBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: FileItem) {
            val context = binding.root.context
            binding.fileName.text = item.name
            binding.fileIcon.setImageResource(FileIcons.iconFor(item))
            val color = ContextCompat.getColor(context, FileIcons.badgeColor(item))
            binding.badge.backgroundTintList = ColorStateList.valueOf(color)
            binding.fileMeta.text = if (item.isDirectory) {
                val count = item.file.list()?.size ?: 0
                context.getString(R.string.folder_items, count) + " · " + DateFormatter.format(item.modified)
            } else {
                SizeFormatter.format(item.size) + " · " + DateFormatter.format(item.modified)
            }
            val isSelected = selected.contains(item.path)
            binding.checkIcon.visibility = if (selectionMode && isSelected) View.VISIBLE else View.GONE
            binding.fileRow.setBackgroundColor(
                if (isSelected) ContextCompat.getColor(context, R.color.selected_row)
                else 0x00000000,
            )
            binding.root.setOnClickListener {
                if (selectionMode) toggle(item) else onClick(item)
            }
            binding.root.setOnLongClickListener {
                if (!selectionMode) onLongClick(item) else toggle(item)
                true
            }
        }
    }
}

class CategoryAdapter(
    private val onClick: (Category) -> Unit,
) : RecyclerView.Adapter<CategoryAdapter.Holder>() {
    private val categories = Category.entries.toList()
    private var counts: Map<Category, Int> = emptyMap()

    fun submitCounts(map: Map<Category, Int>) {
        counts = map
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun getItemCount(): Int = categories.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(categories[position])
    }

    inner class Holder(private val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(category: Category) {
            val context = binding.root.context
            binding.categoryName.setText(FileIcons.categoryTitle(category))
            binding.categoryIcon.setImageResource(FileIcons.categoryIcon(category))
            binding.categoryCount.text = (counts[category] ?: 0).toString()
            val color = ContextCompat.getColor(context, FileIcons.categoryColor(category))
            binding.categoryBadge.backgroundTintList = ColorStateList.valueOf(color)
            binding.root.setOnClickListener { onClick(category) }
        }
    }
}

class FavoriteAdapter(
    private val onClick: (File) -> Unit,
) : RecyclerView.Adapter<FavoriteAdapter.Holder>() {
    private val items = mutableListOf<File>()

    fun submit(list: List<File>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemFileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    inner class Holder(private val binding: ItemFileBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(folder: File) {
            binding.fileName.text = folder.name
            binding.fileMeta.text = folder.absolutePath
            binding.fileIcon.setImageResource(R.drawable.ic_star)
            binding.badge.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(binding.root.context, R.color.oneui_blue),
            )
            binding.checkIcon.visibility = View.GONE
            binding.root.setOnClickListener { onClick(folder) }
        }
    }
}

class BreadcrumbAdapter(
    private val onClick: (File) -> Unit,
) : RecyclerView.Adapter<BreadcrumbAdapter.Holder>() {
    private val items = mutableListOf<Pair<String, File>>()

    fun submit(list: List<Pair<String, File>>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemBreadcrumbBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position], position == items.lastIndex)
    }

    inner class Holder(private val binding: ItemBreadcrumbBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Pair<String, File>, last: Boolean) {
            binding.crumbLabel.text = item.first
            binding.crumbChevron.visibility = if (last) View.GONE else View.VISIBLE
            binding.crumbLabel.setOnClickListener { onClick(item.second) }
        }
    }
}
