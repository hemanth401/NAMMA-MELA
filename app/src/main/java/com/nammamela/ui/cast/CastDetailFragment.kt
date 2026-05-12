package com.nammamela.ui.cast

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.nammamela.R

class CastDetailFragment : Fragment() {

    private lateinit var viewModel: CastViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_cast_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[CastViewModel::class.java]

        val castId = arguments?.getInt("castId", -1) ?: -1

        val ivPhoto = view.findViewById<ImageView>(R.id.ivCastPhoto)
        val tvName = view.findViewById<TextView>(R.id.tvCastName)
        val tvRole = view.findViewById<TextView>(R.id.tvCastRole)
        val ratingBar = view.findViewById<RatingBar>(R.id.ratingBar)
        val tvRating = view.findViewById<TextView>(R.id.tvRating)
        val tvRatingCount = view.findViewById<TextView>(R.id.tvRatingCount)
        val tvBio = view.findViewById<TextView>(R.id.tvBio)
        val tvExperience = view.findViewById<TextView>(R.id.tvExperience)
        val tvAwards = view.findViewById<TextView>(R.id.tvAwards)
        val btnBack = view.findViewById<ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener { findNavController().popBackStack() }

        viewModel.allCastMembers.observe(viewLifecycleOwner) { castList ->
            val member = castList.find { it.id == castId } ?: return@observe

            tvName.text = member.name
            tvRole.text = member.role
            tvBio.text = member.bio.ifBlank { "A talented performer in traditional theater." }
            tvExperience.text = member.experience.ifBlank { "Professional theater artist" }
            tvAwards.text = member.awards.ifBlank { "Multiple recognitions" }
            tvRating.text = if (member.ratingCount > 0) String.format("%.1f", member.rating) else "—"
            tvRatingCount.text = "(${member.ratingCount} votes)"
            ratingBar.rating = member.rating

            val photoSource = member.localPhotoPath.ifBlank { member.photoUrl }
            Glide.with(this).load(photoSource)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .placeholder(R.color.maroon_primary)
                .into(ivPhoto)

            ratingBar.setOnRatingBarChangeListener { _, rating, fromUser ->
                if (fromUser) viewModel.updateRating(member.id, rating)
            }
        }
    }
}
