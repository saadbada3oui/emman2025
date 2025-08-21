package com.panotv.streaming.ui.settings

import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.panotv.streaming.R

class DebugInfoDialogFragment : DialogFragment() {
    
    companion object {
        private const val ARG_DEBUG_INFO = "debug_info"
        
        fun newInstance(debugInfo: String): DebugInfoDialogFragment {
            val fragment = DebugInfoDialogFragment()
            val args = Bundle().apply {
                putString(ARG_DEBUG_INFO, debugInfo)
            }
            fragment.arguments = args
            return fragment
        }
    }
    
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val debugInfo = arguments?.getString(ARG_DEBUG_INFO) ?: ""
        
        return AlertDialog.Builder(requireContext())
            .setTitle("Debug Information")
            .setMessage(debugInfo)
            .setPositiveButton(getString(R.string.ok)) { dialog, _ ->
                dialog.dismiss()
            }
            .setNeutralButton("Copy") { _, _ ->
                copyToClipboard(debugInfo)
            }
            .create()
    }
    
    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Debug Info", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(requireContext(), "Debug info copied to clipboard", Toast.LENGTH_SHORT).show()
    }
}