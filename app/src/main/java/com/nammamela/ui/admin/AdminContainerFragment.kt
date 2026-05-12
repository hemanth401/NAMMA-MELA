package com.nammamela.ui.admin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import com.nammamela.R
import com.nammamela.util.Constants

/**
 * Container Fragment for Admin section.
 * Manages the transition between Login and Panel views.
 * Uses SharedPreferences for PIN verification.
 */
class AdminContainerFragment : Fragment() {

    private var isLoggedIn = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val frameLayout = FrameLayout(requireContext()).apply {
            id = R.id.admin_container
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        return frameLayout
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (savedInstanceState == null) {
            showLoginFragment()
        }
    }

    private fun showLoginFragment() {
        isLoggedIn = false
        childFragmentManager.beginTransaction()
            .replace(R.id.admin_container, AdminLoginFragment())
            .commit()
    }

    fun showPanelFragment() {
        isLoggedIn = true
        childFragmentManager.beginTransaction()
            .replace(R.id.admin_container, AdminPanelFragment())
            .commit()
    }

    fun logout() {
        showLoginFragment()
    }

    fun getManagerPin(): String {
        val prefs = requireContext().getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(Constants.PREF_MANAGER_PIN, Constants.DEFAULT_MANAGER_PIN) ?: Constants.DEFAULT_MANAGER_PIN
    }

    fun setManagerPin(newPin: String) {
        val prefs = requireContext().getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(Constants.PREF_MANAGER_PIN, newPin).apply()
    }
}
