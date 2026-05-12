package com.nammamela.ui.booking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nammamela.R

class BookingHistoryFragment : Fragment() {

    private lateinit var viewModel: BookingViewModel
    private lateinit var adapter: BookingHistoryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_booking_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[BookingViewModel::class.java]

        val rvBookings = view.findViewById<RecyclerView>(R.id.rvBookings)
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmptyBookings)

        adapter = BookingHistoryAdapter { booking ->
            try {
                findNavController().navigate(
                    R.id.action_bookings_to_booking_confirmation,
                    bundleOf("bookingId" to booking.id)
                )
            } catch (e: Exception) {
                // Prevent crash from double-tap or invalid state
            }
        }

        rvBookings.layoutManager = LinearLayoutManager(requireContext())
        rvBookings.adapter = adapter

        viewModel.allBookings.observe(viewLifecycleOwner) { bookings ->
            adapter.submitList(bookings)
            if (bookings.isNullOrEmpty()) {
                tvEmpty.visibility = View.VISIBLE
                rvBookings.visibility = View.GONE
            } else {
                tvEmpty.visibility = View.GONE
                rvBookings.visibility = View.VISIBLE
            }
        }
    }
}
