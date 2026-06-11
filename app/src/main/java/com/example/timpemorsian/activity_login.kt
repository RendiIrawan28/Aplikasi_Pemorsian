package com.example.timpemorsian

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.timpemorsian.api.ApiClient
import com.example.timpemorsian.model.LoginRequest
import com.example.timpemorsian.model.LoginResponse
import com.example.timpemorsian.utils.LoadingDialog
import com.example.timpemorsian.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class activity_login : AppCompatActivity() {
    private lateinit var loading: LoadingDialog
    private lateinit var session: SessionManager

    private lateinit var edtUsername: TextInputEditText
    private lateinit var edtPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        session = SessionManager(this)

        if (session.isLogin()) {
            openMainActivity()
            return
        }

        setContentView(R.layout.activity_login)

        loading = LoadingDialog(this)

        initView()
        setupListener()
    }

    private fun initView() {
        edtUsername = findViewById(R.id.edtUsername)
        edtPassword = findViewById(R.id.edtPassword)
        btnLogin = findViewById(R.id.btnLogin)
    }

    private fun setupListener() {
        btnLogin.setOnClickListener {
            login()
        }
    }

    private fun login() {
        val username = edtUsername.text.toString().trim()
        val password = edtPassword.text.toString().trim()

        if (username.isEmpty()) {
            edtUsername.error = "Username wajib diisi"
            edtUsername.requestFocus()
            return
        }

        if (password.isEmpty()) {
            edtPassword.error = "Password wajib diisi"
            edtPassword.requestFocus()
            return
        }

        val request = LoginRequest(
            username = username,
            password = password
        )

        loading.show()

        ApiClient.instance
            .login(request)
            .enqueue(object : Callback<LoginResponse> {

                override fun onResponse(
                    call: Call<LoginResponse>,
                    response: Response<LoginResponse>
                ) {
                    loading.dismiss()

                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        val user = body.data

                        if (user == null) {
                            toast("Data user tidak ditemukan")
                            return
                        }

                        if (
                            user.divisi != "Pemorsian" &&
                            user.divisi != "Semua" &&
                            user.role != "Admin"
                        ) {
                            toast("Akun ini bukan untuk divisi Pemorsian")
                            return
                        }

                        session.saveLogin(
                            id = user.id ?: "",
                            username = user.username ?: username,
                            nama = user.nama ?: "",
                            role = user.role ?: "",
                            divisi = user.divisi ?: "",
                            status = user.status ?: ""
                        )

                        toast("Selamat datang ${user.nama}")
                        openMainActivity()

                    } else {
                        toast(body?.message ?: "Login gagal")
                    }
                }

                override fun onFailure(
                    call: Call<LoginResponse>,
                    t: Throwable
                ) {
                    loading.dismiss()
                    toast(t.message ?: "Terjadi kesalahan")
                }
            })
    }

    private fun openMainActivity() {
        startActivity(
            Intent(this, MainActivity::class.java)
        )
        finish()
    }

    private fun toast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}