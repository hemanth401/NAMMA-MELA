package com.nammamela.util

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.nammamela.data.local.entity.BookingEntity
import com.nammamela.data.local.entity.CastMemberEntity
import com.nammamela.data.local.entity.FanCommentEntity
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * CSV exporter utility. Saves data as CSV files to Downloads folder.
 */
object CsvExporter {

    private val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

    fun exportBookings(context: Context, bookings: List<BookingEntity>): Boolean {
        val fileName = "NammaMela_Bookings_${dateFormat.format(Date())}.csv"
        val header = "Booking ID,Booker Name,Seats,Seat Count,Play,Show Time,Venue,Date,Timestamp\n"
        val rows = bookings.joinToString("\n") { b ->
            "\"${b.bookingId}\",\"${b.bookerName}\",\"${b.seatIds}\",${b.seatCount},\"${b.playName}\",\"${b.showTime}\",\"${b.venue}\",\"${b.date}\",${b.timestamp}"
        }
        return writeToDownloads(context, fileName, header + rows)
    }

    fun exportFanWall(context: Context, comments: List<FanCommentEntity>): Boolean {
        val fileName = "NammaMela_FanWall_${dateFormat.format(Date())}.csv"
        val header = "ID,Author,Comment,Timestamp\n"
        val rows = comments.joinToString("\n") { c ->
            "${c.id},\"${c.authorName}\",\"${c.comment.replace("\"", "'")}\",${c.timestamp}"
        }
        return writeToDownloads(context, fileName, header + rows)
    }

    fun exportCast(context: Context, cast: List<CastMemberEntity>): Boolean {
        val fileName = "NammaMela_Cast_${dateFormat.format(Date())}.csv"
        val header = "ID,Name,Role,Bio,Experience,Awards,Rating,Rating Count\n"
        val rows = cast.joinToString("\n") { c ->
            "${c.id},\"${c.name}\",\"${c.role}\",\"${c.bio.replace("\"", "'")}\",\"${c.experience}\",\"${c.awards}\",${c.rating},${c.ratingCount}"
        }
        return writeToDownloads(context, fileName, header + rows)
    }

    private fun writeToDownloads(context: Context, fileName: String, content: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "text/csv")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                uri?.let {
                    val os: OutputStream? = context.contentResolver.openOutputStream(it)
                    os?.use { stream -> stream.write(content.toByteArray(Charsets.UTF_8)) }
                }
            } else {
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = java.io.File(dir, fileName)
                file.writeText(content, Charsets.UTF_8)
            }
            Toast.makeText(context, "✅ Exported: $fileName", Toast.LENGTH_LONG).show()
            true
        } catch (e: Exception) {
            Toast.makeText(context, "❌ Export failed: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }
}
