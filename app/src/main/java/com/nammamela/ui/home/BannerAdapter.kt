package com.nammamela.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nammamela.R

/**
 * Adapter for the auto-scrolling hero banner on the Home screen.
 * Displays promotional slides for the current play.
 */
class BannerAdapter(
    private val slides: List<BannerSlide>,
    private val onSlideClick: ((Int) -> Unit)? = null
) : RecyclerView.Adapter<BannerAdapter.SlideViewHolder>() {

    data class BannerSlide(
        val imageResId: Int,
        val label: String,
        val title: String,
        val subtitle: String
    )

    inner class SlideViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivSlideImage: ImageView = view.findViewById(R.id.ivSlideImage)
        val tvSlideLabel: TextView = view.findViewById(R.id.tvSlideLabel)
        val tvSlideTitle: TextView = view.findViewById(R.id.tvSlideTitle)
        val tvSlideSubtitle: TextView = view.findViewById(R.id.tvSlideSubtitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlideViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_banner_slide, parent, false)
        return SlideViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlideViewHolder, position: Int) {
        val slide = slides[position]
        holder.ivSlideImage.setImageResource(slide.imageResId)
        holder.tvSlideLabel.text = slide.label
        holder.tvSlideTitle.text = slide.title
        holder.tvSlideSubtitle.text = slide.subtitle
        holder.itemView.setOnClickListener { onSlideClick?.invoke(position) }
    }

    override fun getItemCount(): Int = slides.size
}
