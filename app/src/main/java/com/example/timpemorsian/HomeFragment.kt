package com.example.timpemorsian

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.timpemorsian.R
import com.example.timpemorsian.api.ApiClient
import com.example.timpemorsian.model.GetPemorsianOmprengRequest
import com.example.timpemorsian.model.GetPemorsianSisaRequest
import com.example.timpemorsian.model.PemorsianOmprengResponse
import com.example.timpemorsian.model.PemorsianSisaResponse
import com.example.timpemorsian.model.AslapDashboardRequest
import com.example.timpemorsian.model.AslapDashboardResponse
import com.example.timpemorsian.utils.LoadingDialog
import com.example.timpemorsian.utils.SessionManager
import com.google.android.material.card.MaterialCardView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar


class HomeFragment : Fragment() {

    private lateinit var loading: LoadingDialog
    private lateinit var session: SessionManager

    private lateinit var txtTanggalAslap: TextView
    private lateinit var txtDistribusiHariIni: TextView
    private lateinit var txtPlanningBesok: TextView

    private lateinit var txtGreeting: TextView
    private lateinit var txtTanggal: TextView
    private lateinit var txtTotalKecil: TextView
    private lateinit var txtTotalBesar: TextView
    private lateinit var txtTotalOmpreng: TextView
    private lateinit var txtTotalSisa: TextView

    private var today = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_home,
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
        loadSummary()
    }

    override fun onResume() {
        super.onResume()

        if (::txtTotalOmpreng.isInitialized) {
            loadSummary()
        }
    }

    private fun initView(view: View) {
        txtGreeting = view.findViewById(R.id.txtGreeting)
        txtTanggal = view.findViewById(R.id.txtTanggal)
        txtTotalKecil = view.findViewById(R.id.txtTotalKecil)
        txtTotalBesar = view.findViewById(R.id.txtTotalBesar)
        txtTotalOmpreng = view.findViewById(R.id.txtTotalOmpreng)
        txtTotalSisa = view.findViewById(R.id.txtTotalSisa)

        txtTanggalAslap = view.findViewById(R.id.txtTanggalAslap)
        txtDistribusiHariIni = view.findViewById(R.id.txtDistribusiHariIni)
        txtPlanningBesok = view.findViewById(R.id.txtPlanningBesok)
    }

    private fun setupDefaultValue() {
        today = getTodayDate()

        txtGreeting.text = "Halo, ${session.getNama()} 👋"
        txtTanggal.text = today
    }

    private fun loadSummary() {
        loadOmprengSummary()
        loadSisaSummary()
        loadAslapDashboard()
    }

    private fun loadOmprengSummary() {
        val request = GetPemorsianOmprengRequest(
            tanggal = today
        )

        ApiClient.instance
            .getPemorsianOmpreng(request)
            .enqueue(object : Callback<PemorsianOmprengResponse> {

                override fun onResponse(
                    call: Call<PemorsianOmprengResponse>,
                    response: Response<PemorsianOmprengResponse>
                ) {
                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        val data = body.data ?: emptyList()

                        var totalKecil = 0
                        var totalBesar = 0

                        for (item in data) {
                            totalKecil += item.qtyOmprengKecil.toIntSafe()
                            totalBesar += item.qtyOmprengBesar.toIntSafe()
                        }

                        txtTotalKecil.text = totalKecil.toString()
                        txtTotalBesar.text = totalBesar.toString()
                        txtTotalOmpreng.text =
                            "Total Ompreng: ${totalKecil + totalBesar}"
                    } else {
                        txtTotalKecil.text = "0"
                        txtTotalBesar.text = "0"
                        txtTotalOmpreng.text = "Total Ompreng: 0"
                    }
                }

                override fun onFailure(
                    call: Call<PemorsianOmprengResponse>,
                    t: Throwable
                ) {
                    txtTotalKecil.text = "0"
                    txtTotalBesar.text = "0"
                    txtTotalOmpreng.text = "Total Ompreng: 0"
                }
            })
    }

    private fun loadSisaSummary() {
        val request = GetPemorsianSisaRequest(
            tanggal = today
        )

        ApiClient.instance
            .getPemorsianSisa(request)
            .enqueue(object : Callback<PemorsianSisaResponse> {

                override fun onResponse(
                    call: Call<PemorsianSisaResponse>,
                    response: Response<PemorsianSisaResponse>
                ) {
                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        val data = body.data ?: emptyList()

                        var totalSisa = 0.0

                        for (item in data) {
                            totalSisa += item.beratSisaKg.toDoubleSafe()
                        }

                        txtTotalSisa.text =
                            "Total Sisa Makanan: $totalSisa Kg"
                    } else {
                        txtTotalSisa.text = "Total Sisa Makanan: 0 Kg"
                    }
                }

                override fun onFailure(
                    call: Call<PemorsianSisaResponse>,
                    t: Throwable
                ) {
                    txtTotalSisa.text = "Total Sisa Makanan: 0 Kg"
                }
            })
    }

    private fun getTodayDate(): String {
        val calendar = Calendar.getInstance()

        val year = calendar.get(Calendar.YEAR)
        val month = String.format("%02d", calendar.get(Calendar.MONTH) + 1)
        val day = String.format("%02d", calendar.get(Calendar.DAY_OF_MONTH))

        return "$year-$month-$day"
    }

    private fun String?.toIntSafe(): Int {
        return this?.toIntOrNull() ?: 0
    }

    private fun String?.toDoubleSafe(): Double {
        return this?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
    }

    private fun loadAslapDashboard() {
        val request = AslapDashboardRequest()

        ApiClient.instance
            .getAslapDashboard(request)
            .enqueue(object : Callback<AslapDashboardResponse> {

                override fun onResponse(
                    call: Call<AslapDashboardResponse>,
                    response: Response<AslapDashboardResponse>
                ) {
                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        val data = body.data

                        txtTanggalAslap.text =
                            "Hari ini: ${data?.tanggalHariIni ?: "-"} | Besok: ${data?.tanggalBesok ?: "-"}"

                        txtDistribusiHariIni.text =
                            (data?.totalDistribusiHariIni ?: 0).toString()

                        txtPlanningBesok.text =
                            (data?.totalPlanningBesok ?: 0).toString()

                    } else {
                        txtTanggalAslap.text = "Dashboard Aslap gagal dimuat"
                        txtDistribusiHariIni.text = "0"
                        txtPlanningBesok.text = "0"
                    }
                }

                override fun onFailure(
                    call: Call<AslapDashboardResponse>,
                    t: Throwable
                ) {
                    txtTanggalAslap.text = "Dashboard Aslap tidak tersedia"
                    txtDistribusiHariIni.text = "0"
                    txtPlanningBesok.text = "0"
                }
            })
    }

    private fun toast(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}