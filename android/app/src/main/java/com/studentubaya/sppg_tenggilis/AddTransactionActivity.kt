package com.studentubaya.sppg_tenggilis

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.studentubaya.sppg_tenggilis.databinding.ActivityMainBinding

class AddTransactionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        binding = ActivityMainBinding.inflate(layoutInflater)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    private val judulPengeluaran = listOf("Makanan", "parkir", "Jajan", "kwi", "belanja shopee", "belanja")
    private val kategoriPengeluaran = listOf("Makan dan Minum", "parkir", "Jajan", "topup", "belanja")
    private val judulPemasukan=listOf("Gaji", "Kiriman Ortu", "Beasiswa", "Freelance", "Jual Barang", "Hadiah / Bonus")
    private val kategoriPemasukan = listOf("Uang Saku", "Gaji / Upah", "Beasiswa", "Penjualan", "Cashback", "Lainnya")

}