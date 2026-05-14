package edu.istu.achipiga.lb5.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.istu.achipiga.lb5.databinding.ItemFlightBinding
import edu.istu.achipiga.lb5.domain.model.Flight

class FlightAdapter(
    private val onFavoriteClick: (Flight) -> Unit,
) : ListAdapter<Flight, FlightAdapter.Vh>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemFlightBinding.inflate(inflater, parent, false)
        return Vh(binding, onFavoriteClick)
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        holder.bind(getItem(position))
    }

    class Vh(
        private val binding: ItemFlightBinding,
        private val onFavoriteClick: (Flight) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Flight) {
            binding.textRouteNumber.text = item.flightNumber
            val detail = "${item.departureIata} (${item.departureName}) → ${item.arrivalIata} (${item.arrivalName})"
            binding.textRouteDetail.text = detail
            val star = if (item.isFavorite) {
                android.R.drawable.btn_star_big_on
            } else {
                android.R.drawable.btn_star_big_off
            }
            binding.buttonFavorite.setImageResource(star)
            binding.buttonFavorite.setOnClickListener { onFavoriteClick(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<Flight>() {
        override fun areItemsTheSame(oldItem: Flight, newItem: Flight): Boolean {
            return oldItem.departureIata == newItem.departureIata && oldItem.arrivalIata == newItem.arrivalIata
        }

        override fun areContentsTheSame(oldItem: Flight, newItem: Flight): Boolean = oldItem == newItem
    }
}
