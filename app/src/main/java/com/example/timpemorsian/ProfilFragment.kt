package com.example.timpemorsian

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.timpemorsian.R
import com.example.timpemorsian.utils.SessionManager
import com.google.android.material.button.MaterialButton

class ProfilFragment : Fragment() {

    private lateinit var session: SessionManager

    private lateinit var txtNama: TextView
    private lateinit var txtUsername: TextView
    private lateinit var txtRole: TextView
    private lateinit var txtDivisi: TextView
    private lateinit var txtStatus: TextView
    private lateinit var btnLogout: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_profil,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())

        initView(view)
        setProfileData()
        setupListener()
    }

    private fun initView(view: View) {
        txtNama = view.findViewById(R.id.txtNama)
        txtUsername = view.findViewById(R.id.txtUsername)
        txtRole = view.findViewById(R.id.txtRole)
        txtDivisi = view.findViewById(R.id.txtDivisi)
        txtStatus = view.findViewById(R.id.txtStatus)
        btnLogout = view.findViewById(R.id.btnLogout)
    }

    private fun setProfileData() {
        txtNama.text = session.getNama().ifEmpty { "Petugas" }
        txtUsername.text = "@${session.getUsername().ifEmpty { "username" }}"
        txtRole.text = session.getRole().ifEmpty { "-" }
        txtDivisi.text = session.getDivisi().ifEmpty { "-" }
        txtStatus.text = session.getStatus().ifEmpty { "-" }
    }

    private fun setupListener() {
        btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Keluar Akun")
            .setMessage("Yakin ingin keluar dari akun ini?")
            .setPositiveButton("Keluar") { _, _ ->
                logout()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun logout() {
        session.logout()

        val intent = Intent(
            requireContext(),
            activity_login::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
    }
}