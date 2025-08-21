package com.panotv.streaming.ui.settings

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.panotv.streaming.BuildConfig
import com.panotv.streaming.R

class AboutDialogFragment : DialogFragment() {
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.about_title))
            .setIcon(R.drawable.ic_logo)
            .setMessage(
                getString(R.string.about_description) + "\n\n" +
                getString(R.string.about_version, BuildConfig.VERSION_NAME) + "\n\n" +
                getString(R.string.about_developer)
            )
            .setPositiveButton(getString(R.string.ok)) { dialog, _ ->
                dialog.dismiss()
            }
            .create()
    }
}