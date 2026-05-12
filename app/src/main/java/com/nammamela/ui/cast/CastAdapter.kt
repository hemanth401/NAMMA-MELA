package com.nammamela.ui.cast

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.nammamela.R
import com.nammamela.data.local.entity.CastMemberEntity

class CastAdapter(
    private val onRatingChanged: (CastMemberEntity, Float) -> Unit,
    private val onCastClicked: (CastMemberEntity) -> Unit
) : ListAdapter<CastMemberEntity, CastAdapter.CastViewHolder>(CastDiffCallback()) {

    inner class CastViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivActorPhoto: ImageView = itemView.findViewById(R.id.ivActorPhoto)
        val tvActorName: TextView = itemView.findViewById(R.id.tvActorName)
        val tvActorRole: TextView = itemView.findViewById(R.id.tvActorRole)
        val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CastViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cast_member, parent, false)
        return CastViewHolder(view)
    }

    override fun onBindViewHolder(holder: CastViewHolder, position: Int) {
        val castMember = getItem(position)
        holder.tvActorName.text = castMember.name
        holder.tvActorRole.text = castMember.role

        val photoSource = castMember.localPhotoPath.ifBlank { castMember.photoUrl }
        Glide.with(holder.itemView.context)
            .load(photoSource)
            .transform(CircleCrop())
            .transition(DrawableTransitionOptions.withCrossFade())
            .placeholder(R.color.maroon_primary)
            .error(R.color.maroon_dark)
            .into(holder.ivActorPhoto)

        holder.ratingBar.rating = castMember.rating
        holder.ratingBar.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) onRatingChanged(castMember, rating)
        }

        // Click to open detail
        holder.itemView.setOnClickListener { onCastClicked(castMember) }

        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(300).setStartDelay((position * 80).toLong()).start()
    }

    class CastDiffCallback : DiffUtil.ItemCallback<CastMemberEntity>() {
        override fun areItemsTheSame(a: CastMemberEntity, b: CastMemberEntity) = a.id == b.id
        override fun areContentsTheSame(a: CastMemberEntity, b: CastMemberEntity) = a == b
    }
}
