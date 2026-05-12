package com.nammamela.ui.home

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.button.MaterialButton
import com.nammamela.R
import com.nammamela.util.LocaleHelper

/**
 * Home Fragment — "Tonight's Play" screen.
 * Displays an auto-scrolling hero banner, play info, duration, show time,
 * venue, AI synopsis, and seat availability badge.
 */
class HomeFragment : Fragment() {

    private lateinit var viewModel: HomeViewModel
    private val bannerHandler = Handler(Looper.getMainLooper())
    private var bannerRunnable: Runnable? = null
    private var currentBannerPage = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]

        val vpBanner = view.findViewById<ViewPager2>(R.id.vpBanner)
        val llDotIndicator = view.findViewById<LinearLayout>(R.id.llDotIndicator)
        val tvPlayName = view.findViewById<TextView>(R.id.tvPlayName)
        val tvShowTime = view.findViewById<TextView>(R.id.tvShowTime)
        val tvDuration = view.findViewById<TextView>(R.id.tvDuration)
        val tvSeatCount = view.findViewById<TextView>(R.id.tvSeatCount)
        val tvSeatCountChip = view.findViewById<TextView>(R.id.tvSeatCountChip)
        val tvSynopsis = view.findViewById<TextView>(R.id.tvSynopsis)
        val tvVenue = view.findViewById<TextView>(R.id.tvVenue)
        val btnBookNow = view.findViewById<MaterialButton>(R.id.btnBookNow)
        val btnViewCast = view.findViewById<MaterialButton>(R.id.btnViewCast)
        val btnAdmin = view.findViewById<ImageButton>(R.id.btnAdmin)
        val btnLanguage = view.findViewById<ImageButton>(R.id.btnLanguage)

        // Setup banner slides
        val slides = listOf(
            BannerAdapter.BannerSlide(
                imageResId = R.drawable.poster_sangeetha_sowbhagya,
                label = "TONIGHT'S PLAY",
                title = "Sangeetha Sowbhagya",
                subtitle = "A mesmerizing tale of love and destiny"
            ),
            BannerAdapter.BannerSlide(
                imageResId = R.drawable.poster_sangeetha_sowbhagya,
                label = "🎟️ BOOK NOW",
                title = "Reserve Your Seats",
                subtitle = "Best seats filling fast — don't miss out!"
            ),
            BannerAdapter.BannerSlide(
                imageResId = R.drawable.poster_sangeetha_sowbhagya,
                label = "⭐ STAR CAST",
                title = "Meet the Artists",
                subtitle = "6 talented performers bringing magic to stage"
            )
        )

        val bannerAdapter = BannerAdapter(slides) { _ ->
            try {
                findNavController().navigate(R.id.navigation_seats)
            } catch (e: Exception) {
                // Prevent crash from rapid double-tap
            }
        }
        vpBanner.adapter = bannerAdapter

        // Setup dot indicators
        setupDotIndicators(llDotIndicator, slides.size)
        updateDotIndicators(llDotIndicator, 0)

        vpBanner.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentBannerPage = position
                updateDotIndicators(llDotIndicator, position)
            }
        })

        // Auto-scroll banner every 4 seconds
        startBannerAutoScroll(vpBanner, slides.size)

        // Observe play data
        viewModel.currentPlay.observe(viewLifecycleOwner) { play ->
            play?.let {
                tvPlayName.text = it.name
                tvShowTime.text = it.showTime
                tvDuration.text = it.duration
                tvSynopsis.text = it.synopsis
                tvVenue.text = "📍 ${it.venue}"
            }
        }

        // Observe seat availability
        viewModel.seatAvailabilityText.observe(viewLifecycleOwner) { text ->
            tvSeatCountChip.text = text
            // Parse available count for the badge
            try {
                val available = text.split("/")[0].trim()
                tvSeatCount.text = "$available seats left"
            } catch (_: Exception) {
                tvSeatCount.text = text
            }
        }

        // Navigation buttons
        btnBookNow.setOnClickListener {
            try {
                findNavController().navigate(R.id.navigation_seats)
            } catch (e: Exception) {
                // Prevent crash from rapid double-tap
            }
        }

        btnViewCast.setOnClickListener {
            try {
                findNavController().navigate(R.id.navigation_cast)
            } catch (e: Exception) {
                // Prevent crash from rapid double-tap
            }
        }

        // Language selector (globe icon) — accessible to all users
        btnLanguage.setOnClickListener {
            showLanguageDialog()
        }

        // Admin panel access (gear icon)
        btnAdmin.setOnClickListener {
            try {
                findNavController().navigate(R.id.navigation_admin)
            } catch (e: Exception) {
                // Prevent crash from rapid double-tap
            }
        }
    }

    private fun setupDotIndicators(container: LinearLayout, count: Int) {
        container.removeAllViews()
        for (i in 0 until count) {
            val dot = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    resources.getDimensionPixelSize(R.dimen.banner_dot_size),
                    resources.getDimensionPixelSize(R.dimen.banner_dot_size)
                ).apply {
                    marginStart = resources.getDimensionPixelSize(R.dimen.banner_dot_margin)
                    marginEnd = resources.getDimensionPixelSize(R.dimen.banner_dot_margin)
                }
                setBackgroundResource(R.drawable.bg_banner_dot)
            }
            container.addView(dot)
        }
    }

    private fun updateDotIndicators(container: LinearLayout, selected: Int) {
        for (i in 0 until container.childCount) {
            val dot = container.getChildAt(i)
            if (i == selected) {
                dot.setBackgroundResource(R.drawable.bg_banner_dot_active)
                dot.layoutParams = LinearLayout.LayoutParams(
                    resources.getDimensionPixelSize(R.dimen.margin_lg),
                    resources.getDimensionPixelSize(R.dimen.banner_dot_size)
                ).apply {
                    marginStart = resources.getDimensionPixelSize(R.dimen.banner_dot_margin)
                    marginEnd = resources.getDimensionPixelSize(R.dimen.banner_dot_margin)
                }
            } else {
                dot.setBackgroundResource(R.drawable.bg_banner_dot)
                dot.layoutParams = LinearLayout.LayoutParams(
                    resources.getDimensionPixelSize(R.dimen.banner_dot_size),
                    resources.getDimensionPixelSize(R.dimen.banner_dot_size)
                ).apply {
                    marginStart = resources.getDimensionPixelSize(R.dimen.banner_dot_margin)
                    marginEnd = resources.getDimensionPixelSize(R.dimen.banner_dot_margin)
                }
            }
        }
    }

    private fun startBannerAutoScroll(viewPager: ViewPager2, totalPages: Int) {
        bannerRunnable = object : Runnable {
            override fun run() {
                currentBannerPage = (currentBannerPage + 1) % totalPages
                viewPager.setCurrentItem(currentBannerPage, true)
                bannerHandler.postDelayed(this, 4000)
            }
        }
        bannerHandler.postDelayed(bannerRunnable!!, 4000)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        bannerRunnable?.let { bannerHandler.removeCallbacks(it) }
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
}
