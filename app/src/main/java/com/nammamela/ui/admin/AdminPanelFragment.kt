package com.nammamela.ui.admin

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.nammamela.R
import com.nammamela.data.local.entity.CastMemberEntity
import com.nammamela.util.CsvExporter
import com.nammamela.util.LocaleHelper
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class AdminPanelFragment : Fragment() {

    private lateinit var viewModel: AdminViewModel
    private val castInputViews = mutableListOf<View>()
    private var pendingPhotoView: View? = null

    private val photoPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { handlePhotoPicked(it) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_admin_panel, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[AdminViewModel::class.java]
        setupPlaySection(view)
        setupCastSection(view)
        setupManagementSection(view)
        observeData(view)
    }

    private fun setupPlaySection(view: View) {
        val etPlayName = view.findViewById<EditText>(R.id.etPlayName)
        val etPosterUrl = view.findViewById<EditText>(R.id.etPosterUrl)
        val etDuration = view.findViewById<EditText>(R.id.etDuration)
        val etShowTime = view.findViewById<EditText>(R.id.etShowTime)
        val etVenue = view.findViewById<EditText>(R.id.etVenue)
        val btnGenerate = view.findViewById<MaterialButton>(R.id.btnGenerateSynopsis)
        val tvSynopsis = view.findViewById<TextView>(R.id.tvSynopsisPreview)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSavePlay)
        var currentSynopsis = ""

        viewModel.currentPlay.observe(viewLifecycleOwner) { play ->
            play?.let {
                if (etPlayName.text.isNullOrEmpty()) {
                    etPlayName.setText(it.name); etPosterUrl.setText(it.posterUrl)
                    etDuration.setText(it.duration); etShowTime.setText(it.showTime)
                    etVenue.setText(it.venue); currentSynopsis = it.synopsis
                }
            }
        }

        btnGenerate.setOnClickListener { viewModel.generateSynopsis(etPlayName.text.toString()) }
        viewModel.generatedSynopsis.observe(viewLifecycleOwner) { synopsis ->
            tvSynopsis.text = synopsis; tvSynopsis.visibility = View.VISIBLE
            currentSynopsis = synopsis
            Toast.makeText(requireContext(), getString(R.string.synopsis_generated), Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            viewModel.updatePlay(
                etPlayName.text.toString(), etPosterUrl.text.toString(),
                etDuration.text.toString(), etShowTime.text.toString(),
                etVenue.text.toString(), currentSynopsis
            )
        }
    }

    private fun setupCastSection(view: View) {
        val llCastInputs = view.findViewById<LinearLayout>(R.id.llCastInputs)
        val btnAdd = view.findViewById<MaterialButton>(R.id.btnAddCastMember)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSaveCast)

        viewModel.allCastMembers.observe(viewLifecycleOwner) { members ->
            if (castInputViews.isEmpty() && members.isNotEmpty()) {
                members.forEach { addCastInputRow(llCastInputs, it) }
            }
        }
        btnAdd.setOnClickListener { addCastInputRow(llCastInputs, null) }
        btnSave.setOnClickListener {
            val members = collectCastData()
            if (members.isNotEmpty()) viewModel.updateCast(members)
        }
    }

    private fun addCastInputRow(container: LinearLayout, existing: CastMemberEntity?) {
        val row = LayoutInflater.from(requireContext()).inflate(R.layout.item_cast_input, container, false)
        val index = castInputViews.size + 1
        row.findViewById<TextView>(R.id.tvCastIndex).text = "Cast #$index"

        existing?.let {
            row.findViewById<EditText>(R.id.etCastName).setText(it.name)
            row.findViewById<EditText>(R.id.etCastRole).setText(it.role)
            row.findViewById<EditText>(R.id.etCastPhoto).setText(it.localPhotoPath.ifBlank { it.photoUrl })
        }

        // Photo upload button
        row.findViewById<EditText>(R.id.etCastPhoto).apply {
            isFocusable = false
            setOnClickListener {
                pendingPhotoView = row
                photoPicker.launch("image/*")
            }
            hint = getString(R.string.upload_photo)
        }

        row.findViewById<ImageButton>(R.id.btnRemove).setOnClickListener {
            container.removeView(row); castInputViews.remove(row)
            castInputViews.forEachIndexed { i, v ->
                v.findViewById<TextView>(R.id.tvCastIndex).text = "Cast #${i + 1}"
            }
        }
        container.addView(row); castInputViews.add(row)
    }

    private fun handlePhotoPicked(uri: Uri) {
        val photoView = pendingPhotoView ?: return
        try {
            val dir = File(requireContext().filesDir, "cast_photos")
            dir.mkdirs()
            val file = File(dir, "cast_${System.currentTimeMillis()}.jpg")
            requireContext().contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output -> input.copyTo(output) }
            }
            photoView.findViewById<EditText>(R.id.etCastPhoto).setText(file.absolutePath)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Photo upload failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun collectCastData(): List<CastMemberEntity> {
        return castInputViews.mapNotNull { view ->
            val name = view.findViewById<EditText>(R.id.etCastName).text.toString()
            val role = view.findViewById<EditText>(R.id.etCastRole).text.toString()
            val photo = view.findViewById<EditText>(R.id.etCastPhoto).text.toString()
            if (name.isNotBlank()) {
                val isLocal = photo.startsWith("/")
                CastMemberEntity(
                    name = name, role = role.ifBlank { "Performer" },
                    photoUrl = if (!isLocal) photo else "",
                    localPhotoPath = if (isLocal) photo else ""
                )
            } else null
        }
    }

    private fun setupManagementSection(view: View) {
        val btnReset = view.findViewById<MaterialButton>(R.id.btnResetSeats)
        val btnClearWall = view.findViewById<MaterialButton>(R.id.btnClearFanWall)
        val btnLogout = view.findViewById<MaterialButton>(R.id.btnLogout)
        val etNewPin = view.findViewById<EditText>(R.id.etNewPin)
        val btnChangePin = view.findViewById<MaterialButton>(R.id.btnChangePin)

        btnReset.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle(getString(R.string.reset_seats))
                .setMessage(getString(R.string.reset_seats_confirm))
                .setPositiveButton(getString(R.string.reset)) { _, _ -> viewModel.resetSeats() }
                .setNegativeButton(getString(R.string.cancel), null).show()
        }

        btnClearWall.setOnClickListener {
            AlertDialog.Builder(requireContext()).setTitle(getString(R.string.clear_fan_wall))
                .setMessage("Clear all comments?")
                .setPositiveButton(getString(R.string.reset)) { _, _ -> viewModel.clearFanWall() }
                .setNegativeButton(getString(R.string.cancel), null).show()
        }

        btnChangePin.setOnClickListener {
            val newPin = etNewPin.text.toString()
            if (newPin.length >= 4) {
                (parentFragment as? AdminContainerFragment)?.setManagerPin(newPin)
                etNewPin.text.clear()
                Toast.makeText(requireContext(), getString(R.string.pin_changed), Toast.LENGTH_SHORT).show()
            }
        }

        btnLogout.setOnClickListener { (parentFragment as? AdminContainerFragment)?.logout() }

        // CSV Export buttons
        view.findViewById<MaterialButton>(R.id.btnExportBookings)?.setOnClickListener {
            lifecycleScope.launch {
                CsvExporter.exportBookings(requireContext(), viewModel.getBookingsForExport())
            }
        }
        view.findViewById<MaterialButton>(R.id.btnExportFanWall)?.setOnClickListener {
            lifecycleScope.launch {
                CsvExporter.exportFanWall(requireContext(), viewModel.getFanWallForExport())
            }
        }
        view.findViewById<MaterialButton>(R.id.btnExportCast)?.setOnClickListener {
            lifecycleScope.launch {
                CsvExporter.exportCast(requireContext(), viewModel.getCastForExport())
            }
        }

        // Language selector
        view.findViewById<MaterialButton>(R.id.btnChangeLanguage)?.setOnClickListener {
            showLanguageDialog()
        }
    }

    private fun showLanguageDialog() {
        val languages = LocaleHelper.supportedLanguages
        val names = languages.values.toTypedArray()
        val codes = languages.keys.toTypedArray()
        val current = LocaleHelper.getLanguage(requireContext())
        val checked = codes.indexOf(current)

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.select_language))
            .setSingleChoiceItems(names, checked) { dialog, which ->
                LocaleHelper.setLocale(requireContext(), codes[which])
                dialog.dismiss()
                LocaleHelper.restartActivity(requireActivity())
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun observeData(view: View) {
        viewModel.actionResult.observe(viewLifecycleOwner) { result ->
            val msg = when (result) {
                "play_saved" -> getString(R.string.saved_successfully)
                "cast_saved" -> getString(R.string.saved_successfully)
                "seats_reset" -> getString(R.string.seats_reset_success)
                "fan_wall_cleared" -> getString(R.string.fan_wall_cleared)
                else -> result
            }
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }
    }
}
