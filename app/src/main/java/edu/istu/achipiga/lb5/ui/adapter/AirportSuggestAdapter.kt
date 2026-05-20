package edu.istu.achipiga.lb5.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.istu.achipiga.lb5.databinding.ItemAirportSuggestBinding
import edu.istu.achipiga.lb5.domain.model.Airport

class AirportSuggestAdapter(
    private val onPick: (Airport) -> Unit,
) : ListAdapter<Airport, AirportSuggestAdapter.Vh>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemAirportSuggestBinding.inflate(inflater, parent, false)
        return Vh(binding, onPick)
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        holder.bind(getItem(position))
    }

    class Vh(
        private val binding: ItemAirportSuggestBinding,
        private val onPick: (Airport) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Airport) {
            binding.textIata.text = item.iataCode
            binding.textName.text = item.name
            binding.root.setOnClickListener { onPick(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<Airport>() {
        override fun areItemsTheSame(oldItem: Airport, newItem: Airport): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Airport, newItem: Airport): Boolean = oldItem == newItem
    }
}
