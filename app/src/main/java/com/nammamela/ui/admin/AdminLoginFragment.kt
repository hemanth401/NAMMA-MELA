package com.nammamela.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.nammamela.R

/**
 * Admin Login Fragment — PIN entry gate.
 * Validates manager PIN before granting access to admin panel.
 */
class AdminLoginFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_admin_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etPin = view.findViewById<EditText>(R.id.etPin)
        val btnUnlock = view.findViewById<MaterialButton>(R.id.btnUnlock)
        val tvError = view.findViewById<TextView>(R.id.tvError)

        btnUnlock.setOnClickListener {
            val enteredPin = etPin.text.toString()
            val container = parentFragment as? AdminContainerFragment

            if (container != null && enteredPin == container.getManagerPin()) {
                tvError.visibility = View.GONE
                container.showPanelFragment()
            } else {
                tvError.visibility = View.VISIBLE
                tvError.text = getString(R.string.wrong_pin)
                // Shake animation for error feedback
                etPin.animate()
                    .translationX(-10f).setDuration(50)
                    .withEndAction {
                        etPin.animate().translationX(10f).setDuration(50).withEndAction {
                            etPin.animate().translationX(0f).setDuration(50).start()
                        }.start()
                    }.start()
            }
        }
    }
}
