package com.nammamela.ui.fanwall

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammamela.R
import com.nammamela.data.local.entity.FanCommentEntity
import com.nammamela.util.DateUtils

/**
 * RecyclerView Adapter for Fan Wall comments.
 * Displays comment cards with author initial, name, timestamp, and message.
 */
class FanCommentAdapter : ListAdapter<FanCommentEntity, FanCommentAdapter.CommentViewHolder>(CommentDiffCallback()) {

    inner class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvAuthorInitial: TextView = itemView.findViewById(R.id.tvAuthorInitial)
        val tvAuthorName: TextView = itemView.findViewById(R.id.tvAuthorName)
        val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)
        val tvComment: TextView = itemView.findViewById(R.id.tvComment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fan_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = getItem(position)

        holder.tvAuthorInitial.text = comment.authorName.firstOrNull()?.uppercase() ?: "?"
        holder.tvAuthorName.text = comment.authorName
        holder.tvTimestamp.text = DateUtils.getRelativeTime(comment.timestamp)
        holder.tvComment.text = comment.comment

        // Slide-in animation
        holder.itemView.translationX = -300f
        holder.itemView.alpha = 0f
        holder.itemView.animate()
            .translationX(0f)
            .alpha(1f)
            .setDuration(300)
            .setStartDelay((position * 50).toLong())
            .start()
    }

    class CommentDiffCallback : DiffUtil.ItemCallback<FanCommentEntity>() {
        override fun areItemsTheSame(oldItem: FanCommentEntity, newItem: FanCommentEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: FanCommentEntity, newItem: FanCommentEntity): Boolean {
            return oldItem == newItem
        }
    }
}
