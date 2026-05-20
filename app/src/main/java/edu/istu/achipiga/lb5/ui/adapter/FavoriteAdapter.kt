package edu.istu.achipiga.lb5.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.istu.achipiga.lb5.databinding.ItemFavoriteBinding
import edu.istu.achipiga.lb5.domain.model.FavoriteRoute

class FavoriteAdapter(
    private val onRemove: (FavoriteRoute) -> Unit,
) : ListAdapter<FavoriteRoute, FavoriteAdapter.Vh>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemFavoriteBinding.inflate(inflater, parent, false)
        return Vh(binding, onRemove)
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        holder.bind(getItem(position))
    }

    class Vh(
        private val binding: ItemFavoriteBinding,
        private val onRemove: (FavoriteRoute) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FavoriteRoute) {
            binding.textFavoriteRoute.text = "${item.departureCode} → ${item.destinationCode}"
            binding.buttonRemove.setOnClickListener { onRemove(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<FavoriteRoute>() {
        override fun areItemsTheSame(oldItem: FavoriteRoute, newItem: FavoriteRoute): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: FavoriteRoute, newItem: FavoriteRoute): Boolean = oldItem == newItem
    }
}
