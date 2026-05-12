package com.nammamela.ui.booking

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammamela.R
import com.nammamela.data.local.entity.BookingEntity

class BookingHistoryAdapter(
    private val onBookingClicked: (BookingEntity) -> Unit
) : ListAdapter<BookingEntity, BookingHistoryAdapter.BookingViewHolder>(BookingDiffCallback()) {

    inner class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPlayName: TextView = itemView.findViewById(R.id.tvBookingPlayName)
        val tvBookingId: TextView = itemView.findViewById(R.id.tvBookingId)
        val tvDate: TextView = itemView.findViewById(R.id.tvBookingDate)
        val tvName: TextView = itemView.findViewById(R.id.tvBookingName)
        val tvSeats: TextView = itemView.findViewById(R.id.tvBookingSeats)
        val tvShowTime: TextView = itemView.findViewById(R.id.tvBookingShowTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = getItem(position)
        holder.tvPlayName.text = booking.playName
        holder.tvBookingId.text = booking.bookingId
        holder.tvDate.text = booking.date
        holder.tvName.text = booking.bookerName
        holder.tvSeats.text = booking.seatIds.replace(",", ", ")
        holder.tvShowTime.text = booking.showTime

        holder.itemView.setOnClickListener { onBookingClicked(booking) }

        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(250).setStartDelay((position * 60).toLong()).start()
    }

    class BookingDiffCallback : DiffUtil.ItemCallback<BookingEntity>() {
        override fun areItemsTheSame(a: BookingEntity, b: BookingEntity) = a.id == b.id
        override fun areContentsTheSame(a: BookingEntity, b: BookingEntity) = a == b
    }
}
