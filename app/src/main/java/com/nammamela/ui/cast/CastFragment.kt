package com.nammamela.ui.cast

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nammamela.R

class CastFragment : Fragment() {

    private lateinit var viewModel: CastViewModel
    private lateinit var castAdapter: CastAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_cast, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[CastViewModel::class.java]

        castAdapter = CastAdapter(
            onRatingChanged = { member, rating -> viewModel.updateRating(member.id, rating) },
            onCastClicked = { member ->
                try {
                    findNavController().navigate(
                        R.id.action_cast_to_detail,
                        bundleOf("castId" to member.id)
                    )
                } catch (e: Exception) {
                    // Prevent crash from double-tap or invalid state
                }
            }
        )

        view.findViewById<RecyclerView>(R.id.rvCast).apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = castAdapter
        }

        viewModel.allCastMembers.observe(viewLifecycleOwner) { castAdapter.submitList(it) }
    }
}
