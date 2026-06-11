package com.example.timpemorsian

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.example.timpemorsian.R
import com.example.timpemorsian.api.ApiClient
import com.example.timpemorsian.model.ApiResponse
import com.example.timpemorsian.model.PemorsianSisaRequest
import com.example.timpemorsian.utils.LoadingDialog
import com.example.timpemorsian.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Calendar

class SisaMakananFragment : Fragment() {

    private lateinit var loading: LoadingDialog
    private lateinit var session: SessionManager

    private lateinit var edtTanggal: TextInputEditText
    private lateinit var edtRute: AutoCompleteTextView
    private lateinit var edtWaktu: TextInputEditText
    private lateinit var edtJenisMakanan: AutoCompleteTextView
    private lateinit var edtBerat: TextInputEditText
    private lateinit var edtKeterangan: TextInputEditText
    private lateinit var edtNamaPetugas: TextInputEditText

    private lateinit var imgPreview: ImageView
    private lateinit var btnKamera: MaterialButton
    private lateinit var btnGaleri: MaterialButton
    private lateinit var btnSimpan: MaterialButton

    private var selectedImageUri: Uri? = null
    private var cameraImageUri: Uri? = null
    private var fotoBase64 = ""
    private var fotoName = ""

    private val requestCameraPermission =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                openCamera()
            } else {
                toast("Izin kamera ditolak")
            }
        }

    private val cameraLauncher =
        registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->
            if (success && cameraImageUri != null) {
                selectedImageUri = cameraImageUri
                imgPreview.setImageURI(selectedImageUri)
                convertImageToBase64(selectedImageUri!!)
            }
        }

    private val galleryLauncher =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                imgPreview.setImageURI(uri)
                convertImageToBase64(uri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_sisa_makanan,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        loading = LoadingDialog(requireContext())
        session = SessionManager(requireContext())

        initView(view)
        setupDefaultValue()
        setupDropdown()
        setupListener()
    }

    private fun initView(view: View) {
        edtTanggal = view.findViewById(R.id.edtTanggal)
        edtRute = view.findViewById(R.id.edtRute)
        edtWaktu = view.findViewById(R.id.edtWaktu)
        edtJenisMakanan = view.findViewById(R.id.edtJenisMakanan)
        edtBerat = view.findViewById(R.id.edtBerat)
        edtKeterangan = view.findViewById(R.id.edtKeterangan)
        edtNamaPetugas = view.findViewById(R.id.edtNamaPetugas)

        imgPreview = view.findViewById(R.id.imgPreview)
        btnKamera = view.findViewById(R.id.btnKamera)
        btnGaleri = view.findViewById(R.id.btnGaleri)
        btnSimpan = view.findViewById(R.id.btnSimpan)
    }

    private fun setupDefaultValue() {
        edtTanggal.setText(getTodayDate())
        edtNamaPetugas.setText(session.getNama())
    }

    private fun setupDropdown() {
        val daftarRute = listOf(
            "Rute 1",
            "Rute 2",
            "Rute 3",
            "Rute 4",
            "Rute 5"
        )

        val adapterRute = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            daftarRute
        )

        edtRute.setAdapter(adapterRute)
        edtRute.setOnClickListener {
            edtRute.showDropDown()
        }

        val daftarJenisMakanan = listOf(
            "Nasi",
            "Lauk",
            "Sayur",
            "Buah",
            "Susu",
            "Snack",
            "Lainnya"
        )

        val adapterJenis = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            daftarJenisMakanan
        )

        edtJenisMakanan.setAdapter(adapterJenis)
        edtJenisMakanan.setOnClickListener {
            edtJenisMakanan.showDropDown()
        }
    }

    private fun setupListener() {
        edtTanggal.setOnClickListener {
            showDatePicker()
        }

        edtWaktu.setOnClickListener {
            showTimePicker()
        }

        btnKamera.setOnClickListener {
            checkCameraPermission()
        }

        btnGaleri.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        btnSimpan.setOnClickListener {
            saveSisaMakanan()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val bulan = String.format("%02d", month + 1)
                val hari = String.format("%02d", dayOfMonth)
                edtTanggal.setText("$year-$bulan-$hari")
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()

        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                val jam = String.format("%02d", hourOfDay)
                val menit = String.format("%02d", minute)
                edtWaktu.setText("$jam:$menit")
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun checkCameraPermission() {
        val permission = Manifest.permission.CAMERA

        if (
            ContextCompat.checkSelfPermission(
                requireContext(),
                permission
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        } else {
            requestCameraPermission.launch(permission)
        }
    }

    private fun openCamera() {
        val file = File(
            requireContext().cacheDir,
            "sisa_makanan_${System.currentTimeMillis()}.jpg"
        )

        cameraImageUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            file
        )

        cameraLauncher.launch(cameraImageUri)
    }

    private fun convertImageToBase64(uri: Uri) {
        try {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(
                    requireContext().contentResolver,
                    uri
                )
                ImageDecoder.decodeBitmap(source)
            } else {
                MediaStore.Images.Media.getBitmap(
                    requireContext().contentResolver,
                    uri
                )
            }

            val resizedBitmap = resizeBitmap(bitmap, 900)

            val outputStream = ByteArrayOutputStream()

            resizedBitmap.compress(
                Bitmap.CompressFormat.JPEG,
                70,
                outputStream
            )

            val bytes = outputStream.toByteArray()

            fotoBase64 = Base64.encodeToString(
                bytes,
                Base64.NO_WRAP
            )

            fotoName = "sisa_makanan_${System.currentTimeMillis()}.jpg"

        } catch (e: Exception) {
            toast(e.message ?: "Gagal memproses foto")
        }
    }

    private fun resizeBitmap(
        bitmap: Bitmap,
        maxSize: Int
    ): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxSize && height <= maxSize) {
            return bitmap
        }

        val ratio = width.toFloat() / height.toFloat()

        val newWidth: Int
        val newHeight: Int

        if (ratio > 1) {
            newWidth = maxSize
            newHeight = (maxSize / ratio).toInt()
        } else {
            newHeight = maxSize
            newWidth = (maxSize * ratio).toInt()
        }

        return Bitmap.createScaledBitmap(
            bitmap,
            newWidth,
            newHeight,
            true
        )
    }

    private fun saveSisaMakanan() {
        val tanggal = edtTanggal.text.toString().trim()
        val rute = edtRute.text.toString().trim()
        val waktu = edtWaktu.text.toString().trim()
        val jenisMakanan = edtJenisMakanan.text.toString().trim()
        val berat = edtBerat.text.toString().trim()
        val keterangan = edtKeterangan.text.toString().trim()
        val petugas = edtNamaPetugas.text.toString().trim()

        if (tanggal.isEmpty()) {
            toast("Tanggal wajib diisi")
            return
        }

        if (waktu.isEmpty()) {
            toast("Waktu cek sisa wajib diisi")
            return
        }

        if (jenisMakanan.isEmpty()) {
            toast("Jenis makanan wajib diisi")
            return
        }

        if (berat.isEmpty()) {
            toast("Berat sisa wajib diisi")
            return
        }

        val request = PemorsianSisaRequest(
            tanggal = tanggal,
            rute = "",
            waktuCekSisa = waktu,
            jenisMakanan = jenisMakanan,
            beratSisaKg = berat,
            keterangan = keterangan,
            namaPetugas = petugas,
            fotoBase64 = fotoBase64,
            fotoName = fotoName
        )

        loading.show()

        ApiClient.instance
            .addPemorsianSisa(request)
            .enqueue(object : Callback<ApiResponse> {

                override fun onResponse(
                    call: Call<ApiResponse>,
                    response: Response<ApiResponse>
                ) {
                    loading.dismiss()

                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        toast(body.message)
                        clearForm()
                    } else {
                        toast(body?.message ?: "Gagal menyimpan sisa makanan")
                    }
                }

                override fun onFailure(
                    call: Call<ApiResponse>,
                    t: Throwable
                ) {
                    loading.dismiss()
                    toast(t.message ?: "Gagal menyimpan sisa makanan")
                }
            })
    }

    private fun clearForm() {
        edtTanggal.setText(getTodayDate())
        edtRute.setText("")
        edtWaktu.setText("")
        edtJenisMakanan.setText("")
        edtBerat.setText("")
        edtKeterangan.setText("")
        edtNamaPetugas.setText(session.getNama())

        imgPreview.setImageResource(R.drawable.bg_summary_soft)

        selectedImageUri = null
        cameraImageUri = null
        fotoBase64 = ""
        fotoName = ""
    }

    private fun getTodayDate(): String {
        val calendar = Calendar.getInstance()

        val year = calendar.get(Calendar.YEAR)
        val month = String.format("%02d", calendar.get(Calendar.MONTH) + 1)
        val day = String.format("%02d", calendar.get(Calendar.DAY_OF_MONTH))

        return "$year-$month-$day"
    }

    private fun toast(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}