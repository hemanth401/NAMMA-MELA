package com.nammamela.ui.seatmap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammamela.R
import com.nammamela.data.local.entity.SeatEntity

class SeatAdapter(
    private val onSeatClicked: (SeatEntity) -> Unit
) : ListAdapter<SeatEntity, SeatAdapter.SeatViewHolder>(SeatDiffCallback()) {

    private val selectedSeatIds = mutableSetOf<String>()
    private val recommendedSeatIds = mutableSetOf<String>()

    inner class SeatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSeatLabel: TextView = itemView.findViewById(R.id.tvSeatLabel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SeatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_seat, parent, false)
        return SeatViewHolder(view)
    }

    override fun onBindViewHolder(holder: SeatViewHolder, position: Int) {
        val seat = getItem(position)
        holder.tvSeatLabel.text = seat.seatId

        when {
            selectedSeatIds.contains(seat.seatId) -> {
                holder.tvSeatLabel.setBackgroundResource(R.drawable.seat_selected)
                holder.tvSeatLabel.setTextColor(holder.itemView.context.getColor(R.color.white))
            }
            recommendedSeatIds.contains(seat.seatId) -> {
                holder.tvSeatLabel.setBackgroundResource(R.drawable.seat_recommended)
                holder.tvSeatLabel.setTextColor(holder.itemView.context.getColor(R.color.white))
            }
            seat.isBooked -> {
                holder.tvSeatLabel.setBackgroundResource(R.drawable.seat_booked)
                holder.tvSeatLabel.setTextColor(holder.itemView.context.getColor(R.color.white))
            }
            else -> {
                holder.tvSeatLabel.setBackgroundResource(R.drawable.seat_available)
                holder.tvSeatLabel.setTextColor(holder.itemView.context.getColor(R.color.text_on_gold))
            }
        }

        holder.itemView.setOnClickListener { onSeatClicked(seat) }
    }

    fun toggleSeatSelection(seatId: String): Boolean {
        return if (selectedSeatIds.contains(seatId)) {
            selectedSeatIds.remove(seatId)
            refreshSeat(seatId)
            false
        } else {
            selectedSeatIds.add(seatId)
            refreshSeat(seatId)
            true
        }
    }

    fun getSelectedSeatIds(): List<String> = selectedSeatIds.toList()
    fun getSelectedCount(): Int = selectedSeatIds.size
    fun clearSelection() {
        val old = selectedSeatIds.toList()
        selectedSeatIds.clear()
        old.forEach { refreshSeat(it) }
    }

    fun setRecommendedSeats(seatIds: List<String>) {
        val old = recommendedSeatIds.toList()
        recommendedSeatIds.clear()
        old.forEach { refreshSeat(it) }
        recommendedSeatIds.addAll(seatIds)
        seatIds.forEach { refreshSeat(it) }
    }

    fun selectRecommendedSeats() {
        selectedSeatIds.addAll(recommendedSeatIds)
        val ids = recommendedSeatIds.toList()
        recommendedSeatIds.clear()
        ids.forEach { refreshSeat(it) }
    }

    private fun refreshSeat(seatId: String) {
        currentList.forEachIndexed { index, seat ->
            if (seat.seatId == seatId) notifyItemChanged(index)
        }
    }

    class SeatDiffCallback : DiffUtil.ItemCallback<SeatEntity>() {
        override fun areItemsTheSame(a: SeatEntity, b: SeatEntity) = a.seatId == b.seatId
        override fun areContentsTheSame(a: SeatEntity, b: SeatEntity) = a == b
    }
}
