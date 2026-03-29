package com.example.fitcheck

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var etUsia: EditText
    private lateinit var etBeratBadan: EditText
    private lateinit var etTinggiBadan: EditText
    private lateinit var rgJenisKelamin: RadioGroup
    private lateinit var rbLakiLaki: RadioButton
    private lateinit var rbPerempuan: RadioButton
    private lateinit var btnCek: Button
    private lateinit var btnReset: Button
    private lateinit var layoutHasil: LinearLayout
    private lateinit var tvKategoriBMI: TextView
    private lateinit var tvNilaiBMI: TextView
    private lateinit var tvBeratIdeal: TextView
    private lateinit var tvSelisih: TextView
    private lateinit var tvKategoriLabel: TextView
    private lateinit var tvAdvice: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etUsia         = findViewById(R.id.etUsia)
        etBeratBadan   = findViewById(R.id.etBeratBadan)
        etTinggiBadan  = findViewById(R.id.etTinggiBadan)
        rgJenisKelamin = findViewById(R.id.rgJenisKelamin)
        rbLakiLaki     = findViewById(R.id.rbLakiLaki)
        rbPerempuan    = findViewById(R.id.rbPerempuan)
        btnCek         = findViewById(R.id.btnCek)
        btnReset       = findViewById(R.id.btnReset)
        layoutHasil    = findViewById(R.id.layoutHasil)
        tvKategoriBMI  = findViewById(R.id.tvKategoriBMI)
        tvNilaiBMI     = findViewById(R.id.tvNilaiBMI)
        tvBeratIdeal   = findViewById(R.id.tvBeratIdeal)
        tvSelisih      = findViewById(R.id.tvSelisih)
        tvKategoriLabel = findViewById(R.id.tvKategoriLabel)
        tvAdvice       = findViewById(R.id.tvAdvice)

        layoutHasil.visibility = View.GONE

        btnCek.setOnClickListener { cekProporsi() }
        btnReset.setOnClickListener { resetForm() }
    }

    private fun cekProporsi() {
        val strUsia   = etUsia.text.toString().trim()
        val strBerat  = etBeratBadan.text.toString().trim()
        val strTinggi = etTinggiBadan.text.toString().trim()

        if (strUsia.isEmpty() || strBerat.isEmpty() || strTinggi.isEmpty()) {
            Toast.makeText(this, "Harap isi semua kolom!", Toast.LENGTH_SHORT).show()
            return
        }
        if (rgJenisKelamin.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Pilih jenis kelamin!", Toast.LENGTH_SHORT).show()
            return
        }

        val usia   = strUsia.toIntOrNull()
        val berat  = strBerat.toDoubleOrNull()
        val tinggi = strTinggi.toDoubleOrNull()

        if (usia == null || berat == null || tinggi == null) {
            Toast.makeText(this, "Masukkan angka yang valid!", Toast.LENGTH_SHORT).show()
            return
        }
        if (usia < 5 || usia > 120) {
            Toast.makeText(this, "Usia harus antara 5 - 120 tahun!", Toast.LENGTH_SHORT).show()
            return
        }
        if (berat < 10.0 || berat > 300.0) {
            Toast.makeText(this, "Berat badan tidak valid!", Toast.LENGTH_SHORT).show()
            return
        }
        if (tinggi < 50.0 || tinggi > 250.0) {
            Toast.makeText(this, "Tinggi badan tidak valid!", Toast.LENGTH_SHORT).show()
            return
        }

        val isLakiLaki    = rbLakiLaki.isChecked
        val tinggiMeter   = tinggi / 100.0
        val bmi           = berat / (tinggiMeter * tinggiMeter)
        val beratIdeal    = if (isLakiLaki) (tinggi - 100) * 0.9 else (tinggi - 100) * 0.85
        val selisih       = berat - beratIdeal
        val selisihAbs    = Math.abs(selisih)

        val df  = DecimalFormat("#.#")
        val df2 = DecimalFormat("#.##")

        val kategori = when {
            bmi < 17.0 -> "Sangat Kurus"
            bmi < 18.5 -> "Kurus"
            bmi < 25.0 -> "Proporsional"
            bmi < 30.0 -> "Berat Berlebih"
            else       -> "Obesitas"
        }

        // Warna badge pakai Color langsung, tidak perlu drawable
        val (bgColor, txtColor) = when (kategori) {
            "Sangat Kurus"  -> Pair("#EDE9FE", "#4C1D95")
            "Kurus"         -> Pair("#DBEAFE", "#1E3A8A")
            "Proporsional"  -> Pair("#D1FAE5", "#065F46")
            "Berat Berlebih"-> Pair("#FEF3C7", "#92400E")
            else            -> Pair("#FEE2E2", "#991B1B")
        }
        tvKategoriBMI.setBackgroundColor(Color.parseColor(bgColor))
        tvKategoriBMI.setTextColor(Color.parseColor(txtColor))

        tvNilaiBMI.text      = df2.format(bmi)
        tvBeratIdeal.text    = "${df.format(beratIdeal)} kg"
        tvKategoriBMI.text   = kategori
        tvKategoriLabel.text = kategori

        tvSelisih.text = when {
            selisih > 0.5  -> "Turunkan ${df.format(selisihAbs)} kg"
            selisih < -0.5 -> "Tambah ${df.format(selisihAbs)} kg"
            else           -> "Sudah ideal!"
        }

        tvAdvice.text = buatAdvice(kategori, selisih, selisihAbs, df, usia, isLakiLaki)

        layoutHasil.visibility = View.VISIBLE
        layoutHasil.alpha = 0f
        layoutHasil.animate().alpha(1f).setDuration(400).start()
    }

    private fun buatAdvice(
        kategori: String, selisih: Double, selisihAbs: Double,
        df: DecimalFormat, usia: Int, isLakiLaki: Boolean
    ): String {
        return when (kategori) {
            "Sangat Kurus" ->
                "Kamu perlu menambah sekitar ${df.format(selisihAbs)} kg. " +
                        "Tingkatkan asupan kalori bergizi seperti protein dan karbohidrat kompleks. " +
                        if (usia < 18) "Di usia pertumbuhan ini, nutrisi yang cukup sangat penting."
                        else "Konsultasikan ke dokter gizi untuk program yang tepat."

            "Kurus" ->
                "Kamu perlu menambah sekitar ${df.format(selisihAbs)} kg. " +
                        "Perbanyak konsumsi makanan bergizi seperti telur, daging, kacang, dan susu. " +
                        if (usia < 18) "Pastikan kebutuhan nutrisi harian terpenuhi."
                        else "Olahraga ringan seperti jalan kaki dapat membantu nafsu makan."

            "Proporsional" ->
                "Selamat! Proporsi tubuhmu sudah ideal. " +
                        "Pertahankan dengan pola makan sehat dan olahraga rutin minimal 150 menit per minggu. " +
                        if (usia >= 40) "Di usia ini, perhatikan juga kesehatan tulang dan sendi."
                        else "Tetap jaga pola hidup sehatmu!"

            "Berat Berlebih" ->
                "Kamu perlu menurunkan sekitar ${df.format(selisihAbs)} kg. " +
                        "Kurangi asupan kalori 300-500 kkal/hari dan olahraga kardio 3-4x seminggu. " +
                        if (usia >= 40) "Konsultasikan program diet ke dokter untuk hasil yang aman."
                        else "Hindari makanan olahan dan minuman manis."

            else ->
                "Kamu perlu menurunkan sekitar ${df.format(selisihAbs)} kg. " +
                        "Kondisi ini berisiko terhadap kesehatan jantung dan diabetes. " +
                        "Sangat disarankan berkonsultasi dengan dokter atau ahli gizi segera."
        }
    }

    private fun resetForm() {
        etUsia.text.clear()
        etBeratBadan.text.clear()
        etTinggiBadan.text.clear()
        rgJenisKelamin.clearCheck()
        layoutHasil.visibility = View.GONE
        etUsia.requestFocus()
    }
}
