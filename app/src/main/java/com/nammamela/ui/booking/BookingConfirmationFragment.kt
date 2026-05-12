package com.nammamela.ui.booking

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.nammamela.NammaMelaApp
import com.nammamela.R
import com.nammamela.util.QrUtils
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class BookingConfirmationFragment : Fragment() {

    private var currentQrBitmap: Bitmap? = null
    private var currentBookingId: String = ""
    private var currentPlayName: String = ""
    private var currentSeats: String = ""
    private var currentShowTime: String = ""
    private var currentVenue: String = ""
    private var currentBookerName: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_booking_confirmation, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bookingId = arguments?.getInt("bookingId", -1) ?: -1
        val app = requireActivity().application as NammaMelaApp

        val tvBookingId  = view.findViewById<TextView>(R.id.tvTicketBookingId)
        val tvPlayName   = view.findViewById<TextView>(R.id.tvTicketPlayName)
        val tvName       = view.findViewById<TextView>(R.id.tvTicketName)
        val tvShowTime   = view.findViewById<TextView>(R.id.tvTicketShowTime)
        val tvSeats      = view.findViewById<TextView>(R.id.tvTicketSeats)
        val tvVenue      = view.findViewById<TextView>(R.id.tvTicketVenue)
        val ivQrCode     = view.findViewById<ImageView>(R.id.ivQrCode)
        val btnShare     = view.findViewById<MaterialButton>(R.id.btnShareTicket)
        val btnBack      = view.findViewById<MaterialButton>(R.id.btnBackToHome)

        // Load booking data from DB
        lifecycleScope.launch {
            val booking = app.bookingRepository.getBookingById(bookingId)
            if (booking == null) {
                Toast.makeText(requireContext(), "Booking not found", Toast.LENGTH_SHORT).show()
                return@launch
            }

            // Cache for share function
            currentBookingId   = booking.bookingId
            currentPlayName    = booking.playName
            currentBookerName  = booking.bookerName
            currentShowTime    = booking.showTime
            currentSeats       = booking.seatIds
            currentVenue       = booking.venue

            // Populate UI
            tvBookingId.text = booking.bookingId
            tvPlayName.text  = booking.playName
            tvName.text      = booking.bookerName
            tvShowTime.text  = booking.showTime
            tvSeats.text     = booking.seatIds.replace(",", ", ")
            tvVenue.text     = booking.venue

            // Generate QR code
            try {
                currentQrBitmap = QrUtils.generateQrBitmap(booking.qrData)
                ivQrCode.setImageBitmap(currentQrBitmap)
            } catch (e: Exception) {
                Log.e("BookingConfirmation", "QR generation failed", e)
            }
        }

        // Share button — wired outside coroutine so it always works
        btnShare.setOnClickListener {
            if (currentBookingId.isBlank()) {
                Toast.makeText(requireContext(), "Still loading...", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            shareTicket()
        }

        btnBack.setOnClickListener {
            try {
                findNavController().popBackStack(R.id.navigation_home, false)
            } catch (e: Exception) {
                try { findNavController().popBackStack() } catch (_: Exception) {}
            }
        }
    }

    // ─── Share ────────────────────────────────────────────────────────────────

    private fun shareTicket() {
        try {
            val qr = currentQrBitmap
            if (qr != null) {
                // Compose everything into a single ticket image
                val ticketBitmap = buildTicketBitmap(qr)
                val cacheDir = File(requireContext().cacheDir, "shared").also { it.mkdirs() }
                val file = File(cacheDir, "ticket_$currentBookingId.png")
                FileOutputStream(file).use { ticketBitmap.compress(Bitmap.CompressFormat.PNG, 95, it) }

                val uri = FileProvider.getUriForFile(
                    requireContext(),
                    "${requireContext().packageName}.fileprovider",
                    file
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(intent, "Share Ticket via"))

            } else {
                // Fallback: text only
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, buildShareText())
                }
                startActivity(Intent.createChooser(intent, "Share Ticket via"))
            }
        } catch (e: Exception) {
            Log.e("BookingConfirmation", "Share failed", e)
            Toast.makeText(requireContext(), "Share failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // ─── Ticket image builder ─────────────────────────────────────────────────

    private fun buildTicketBitmap(qr: Bitmap): Bitmap {
        val W = 900
        val H = 1420
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // Dark background
        canvas.drawColor(Color.parseColor("#1A0A0A"))

        // Card
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2D1515") }
        canvas.drawRoundRect(RectF(30f, 30f, W - 30f, H - 30f), 40f, 40f, cardPaint)

        // Gold border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E8B730")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(RectF(30f, 30f, W - 30f, H - 30f), 40f, 40f, borderPaint)

        // Red header banner
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#8B0000") }
        canvas.drawRoundRect(RectF(30f, 30f, W - 30f, 210f), 40f, 40f, headerPaint)
        canvas.drawRect(30f, 170f, W - 30f, 210f, headerPaint)

        // App title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E8B730")
            textSize = 54f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("NAMMA MELA", W / 2f, 120f, titlePaint)

        val taglinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFECB3")
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Official Event Ticket  🎭", W / 2f, 180f, taglinePaint)

        // Play name
        val playPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E8B730")
            textSize = 52f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(currentPlayName, W / 2f, 295f, playPaint)

        // Divider
        val divPaint = Paint().apply {
            color = Color.parseColor("#55E8B730")
            strokeWidth = 2f
        }
        canvas.drawLine(80f, 325f, W - 80f, 325f, divPaint)

        // Detail rows
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#999999")
            textSize = 26f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 34f
            typeface = Typeface.DEFAULT_BOLD
        }
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E8B730")
            textSize = 34f
            typeface = Typeface.DEFAULT_BOLD
        }

        var y = 390f
        fun row(label: String, value: String, gold: Boolean = false) {
            canvas.drawText(label.uppercase(), 90f, y, labelPaint)
            canvas.drawText(value, 90f, y + 46f, if (gold) goldPaint else valuePaint)
            y += 118f
        }

        row("Guest Name", currentBookerName)
        row("Booking ID", currentBookingId)
        row("Seats",      currentSeats.replace(",", "  •  "), gold = true)
        row("Show Time",  currentShowTime)
        row("Venue",      currentVenue)

        // Divider above QR
        canvas.drawLine(80f, y + 10f, W - 80f, y + 10f, divPaint)
        y += 50f

        // QR — centered in white box
        val qrSize = 300
        val qrX = (W - qrSize) / 2
        val qrBgPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRoundRect(RectF(qrX - 20f, y - 10f, qrX + qrSize + 20f, y + qrSize + 20f), 16f, 16f, qrBgPaint)
        canvas.drawBitmap(Bitmap.createScaledBitmap(qr, qrSize, qrSize, false), qrX.toFloat(), y, Paint())
        y += qrSize + 50f

        // Footer hint
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#777777")
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Show this at the entrance • Namma Mela", W / 2f, y, footerPaint)

        return bmp
    }

    private fun buildShareText() = """
🎭 NAMMA MELA — TICKET 🎫

Booking : $currentBookingId
Play    : $currentPlayName
Guest   : $currentBookerName
Seats   : ${currentSeats.replace(",", ", ")}
Time    : $currentShowTime
Venue   : $currentVenue

Show this at the entrance!
    """.trimIndent()
}
