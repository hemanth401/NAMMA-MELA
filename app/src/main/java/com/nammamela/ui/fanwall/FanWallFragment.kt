package com.nammamela.ui.fanwall

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nammamela.R

/**
 * Fan Wall Fragment — Comment board for post-show appreciation.
 * Fans can post applause messages that display chronologically.
 */
class FanWallFragment : Fragment() {

    private lateinit var viewModel: FanWallViewModel
    private lateinit var commentAdapter: FanCommentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_fan_wall, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[FanWallViewModel::class.java]

        val rvComments = view.findViewById<RecyclerView>(R.id.rvComments)
        val tvEmptyState = view.findViewById<TextView>(R.id.tvEmptyState)
        val etAuthorName = view.findViewById<EditText>(R.id.etAuthorName)
        val etComment = view.findViewById<EditText>(R.id.etComment)
        val btnSend = view.findViewById<ImageButton>(R.id.btnSend)

        commentAdapter = FanCommentAdapter()

        rvComments.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = commentAdapter
        }

        // Observe comments
        viewModel.allComments.observe(viewLifecycleOwner) { comments ->
            commentAdapter.submitList(comments)

            // Toggle empty state
            if (comments.isNullOrEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                rvComments.visibility = View.GONE
            } else {
                tvEmptyState.visibility = View.GONE
                rvComments.visibility = View.VISIBLE
            }
        }

        // Send button
        btnSend.setOnClickListener {
            val name = etAuthorName.text.toString()
            val comment = etComment.text.toString()
            viewModel.postComment(name, comment)
        }

        // Observe post result
        viewModel.postResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                "success" -> {
                    etComment.text.clear()
                    Toast.makeText(requireContext(), getString(R.string.comment_posted), Toast.LENGTH_SHORT).show()
                    // Scroll to top to show new comment
                    rvComments.scrollToPosition(0)
                }
                "empty_comment" -> {
                    Toast.makeText(requireContext(), getString(R.string.empty_comment_error), Toast.LENGTH_SHORT).show()
                }
                "empty_name" -> {
                    Toast.makeText(requireContext(), getString(R.string.empty_name_error), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
