package com.nammamela.ui.seatmap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.nammamela.R
import com.nammamela.data.local.entity.SeatEntity
import com.nammamela.util.Constants

class SeatMapFragment : Fragment() {

    private lateinit var viewModel: SeatMapViewModel
    private lateinit var seatAdapter: SeatAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_seat_map, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[SeatMapViewModel::class.java]

        val rvSeatMap = view.findViewById<RecyclerView>(R.id.rvSeatMap)
        val tvSeatCounter = view.findViewById<TextView>(R.id.tvSeatCounter)
        val tvSelectedCount = view.findViewById<TextView>(R.id.tvSelectedCount)
        val btnAiRecommend = view.findViewById<MaterialButton>(R.id.btnAiRecommend)
        val etGroupSize = view.findViewById<EditText>(R.id.etGroupSize)
        val llBottomBar = view.findViewById<LinearLayout>(R.id.llBottomBar)
        val tvSelectionSummary = view.findViewById<TextView>(R.id.tvSelectionSummary)
        val btnConfirmBooking = view.findViewById<MaterialButton>(R.id.btnConfirmBooking)

        seatAdapter = SeatAdapter { seat -> onSeatClicked(seat, tvSelectedCount, llBottomBar, tvSelectionSummary) }

        rvSeatMap.apply {
            layoutManager = GridLayoutManager(requireContext(), Constants.SEATS_PER_ROW)
            adapter = seatAdapter
            setHasFixedSize(true)
        }

        viewModel.allSeats.observe(viewLifecycleOwner) { seats -> seatAdapter.submitList(seats) }

        viewModel.bookedCount.observe(viewLifecycleOwner) { booked ->
            val total = viewModel.totalCount.value ?: Constants.SEAT_ROWS * Constants.SEATS_PER_ROW
            tvSeatCounter.text = getString(R.string.seats_booked_format, booked ?: 0, total)
        }
        viewModel.totalCount.observe(viewLifecycleOwner) { total ->
            val booked = viewModel.bookedCount.value ?: 0
            tvSeatCounter.text = getString(R.string.seats_booked_format, booked, total ?: 0)
        }

        // AI Group Recommendation
        btnAiRecommend.setOnClickListener {
            val groupSize = etGroupSize.text.toString().toIntOrNull() ?: 1
            viewModel.recommendGroupSeats(groupSize)
        }

        viewModel.recommendedSeats.observe(viewLifecycleOwner) { seats ->
            if (seats == null) return@observe
            if (seats.isNotEmpty()) {
                seatAdapter.setRecommendedSeats(seats.map { it.seatId })
                Toast.makeText(requireContext(),
                    "🤖 AI recommends: ${seats.joinToString(", ") { it.seatId }}",
                    Toast.LENGTH_LONG).show()

                AlertDialog.Builder(requireContext())
                    .setTitle("Accept AI Recommendation?")
                    .setMessage("Select seats: ${seats.joinToString(", ") { it.seatId }}?")
                    .setPositiveButton("Accept") { _, _ ->
                        seatAdapter.selectRecommendedSeats()
                        updateSelectionUI(tvSelectedCount, llBottomBar, tvSelectionSummary)
                    }
                    .setNegativeButton("No, thanks", null)
                    .show()
            } else {
                Toast.makeText(requireContext(), getString(R.string.no_seats_available), Toast.LENGTH_SHORT).show()
            }
        }

        // Confirm multi-booking
        btnConfirmBooking.setOnClickListener {
            val selectedIds = seatAdapter.getSelectedSeatIds()
            if (selectedIds.isEmpty()) return@setOnClickListener
            showBookingDialog(selectedIds)
        }

        // Booking result → navigate to confirmation
        viewModel.bookingResult.observe(viewLifecycleOwner) { booking ->
            booking?.let {
                seatAdapter.clearSelection()
                llBottomBar.visibility = View.GONE
                tvSelectedCount.visibility = View.GONE
                viewModel.clearBookingResult()
                try {
                    findNavController().navigate(
                        R.id.action_seats_to_booking_confirmation,
                        bundleOf("bookingId" to it.id)
                    )
                } catch (e: Exception) {
                    // Prevent crash from double-navigation or invalid state
                }
            }
        }
    }

    private fun onSeatClicked(seat: SeatEntity, tvSelectedCount: TextView, llBottomBar: LinearLayout, tvSelectionSummary: TextView) {
        if (seat.isBooked) {
            Toast.makeText(requireContext(), getString(R.string.seat_already_booked), Toast.LENGTH_SHORT).show()
            return
        }
        seatAdapter.toggleSeatSelection(seat.seatId)
        updateSelectionUI(tvSelectedCount, llBottomBar, tvSelectionSummary)
    }

    private fun updateSelectionUI(tvSelectedCount: TextView, llBottomBar: LinearLayout, tvSelectionSummary: TextView) {
        val count = seatAdapter.getSelectedCount()
        if (count > 0) {
            tvSelectedCount.visibility = View.VISIBLE
            tvSelectedCount.text = "$count Selected"
            llBottomBar.visibility = View.VISIBLE
            tvSelectionSummary.text = "${seatAdapter.getSelectedSeatIds().joinToString(", ")}"
        } else {
            tvSelectedCount.visibility = View.GONE
            llBottomBar.visibility = View.GONE
        }
    }

    private fun showBookingDialog(seatIds: List<String>) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_book_seat, null)
        val etName = dialogView.findViewById<EditText>(R.id.etBookerName)
        val tvSeatInfo = dialogView.findViewById<TextView>(R.id.tvSeatInfo)
        tvSeatInfo.text = "Seats: ${seatIds.joinToString(", ")} (${seatIds.size} seats)"

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.confirm_booking))
            .setView(dialogView)
            .setPositiveButton("🎫 Book Now") { _, _ ->
                val name = etName.text.toString().ifBlank { "Fan" }
                viewModel.bookMultipleSeats(seatIds, name)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
}
