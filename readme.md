# SPPG Tenggilis — Aplikasi Manajemen Keuangan Mahasiswa

Aplikasi Android untuk membantu mahasiswa (terutama anak kos) mengatur uang saku: mencatat pemasukan dan pengeluaran, menetapkan anggaran per kategori, menabung untuk target, dan melihat **batas jajan harian** lewat fitur **Survival Mode**. Ada juga **Split Bill** dengan tagihan lewat WhatsApp dan **bukti struk** dari kamera.

Project UAS **Native Mobile Programming (1604C052)**

## Tim

| Nama | NRP | Bagian utama |
|---|---|---|
| Albert | `160424028` | Konfigurasi project, login/register, MainActivity + navigasi, Home + Survival Mode |
| Kevin | `160424027` | Transaksi (daftar, tambah, edit, detail), Split Bill, bukti struk, laporan |
| Valent | `160424011` | Material Theme, Budgets, Goals, Profil |

Nama kelompok: `SPPG Tenggilis`

## Fitur

### 1. Akun
- **Register** akun baru (nama lengkap, username, password, konfirmasi password).
- **Login**, lalu sesi pengguna disimpan di `SharedPreferences`.
- **Logout** dari halaman Profil (sesi dihapus dan kembali ke halaman login).

### 2. Home dan Survival Mode
- Kartu **Total Saldo** dan **Quick Overview**: pemasukan, pengeluaran, tabungan, dan investasi bulan ini.
- **Survival Mode**: menghitung **Batas Jajan Hari Ini** dari sisa saldo dibagi sisa hari menuju tanggal kiriman berikutnya.
- **Progress bar kesehatan dompet** dengan tiga status: *Mode Sultan*, *Masih Aman*, dan *Mode Kritis*.
- **Update Saldo** dan **Tanggal Kiriman** (memakai `DatePickerDialog`).
- Empat tombol pintas: **Catat**, **Split Bill**, **Kiriman**, dan **Laporan**.

### 3. Transaksi
- Daftar transaksi **dikelompokkan per tanggal** (kartu per hari beserta total hariannya), ditampilkan dengan `RecyclerView`.
- Ringkasan pemasukan dan pengeluaran, serta **filter** Semua / Pemasukan / Pengeluaran (`RadioButton`).
- **Tambah transaksi** (`AddTransactionActivity`): jenis (`RadioButton`), tanggal (`DatePickerDialog`), metode bayar dan kategori (`Spinner`), nominal, dan judul (`EditText`).
- **Edit** dan **hapus** transaksi (dengan dialog konfirmasi).
- **Detail transaksi**: info lengkap, bukti struk, tombol Edit dan Hapus.

### 4. Split Bill dan Tagih via WhatsApp
- Khusus pengeluaran: centang **"Split Bill"** (`CheckBox`), lalu isi nominal patungan.
- **Pilih Kontak** teman lewat Implicit Intent `ACTION_PICK`.
- Di halaman Detail, tombol **Kirim Melalui WhatsApp** membuka WhatsApp dengan pesan tagihan yang sudah terisi (`ACTION_VIEW`).

### 5. Bukti Struk Cepat
- Ambil foto struk dengan **kamera** (`MediaStore.ACTION_IMAGE_CAPTURE`, lengkap dengan permintaan izin `CAMERA` saat runtime).
- Pratinjau struk ditampilkan di `ImageView`, dan fotonya disimpan di database sebagai teks base64.

### 6. Budgets (Anggaran Bulanan)
- Daftar anggaran per kategori dengan progres pemakaian, total batas, terpakai, dan sisa.
- **Tambah**, **edit**, dan **hapus** anggaran.

### 7. Goals (Target Tabungan)
- Daftar target tabungan dengan gambar (dimuat dengan **Picasso**), nominal target, dan nominal terkumpul.
- **Tambah**, **edit**, dan **hapus** target, serta **Tambah Tabungan** (setoran ke target).

### 8. Laporan Pengeluaran
- Total pengeluaran **bulan berjalan** beserta **rincian per kategori** (persentase dan nominal, dengan progress bar).
- Tombol **Bagikan Laporan** ke aplikasi lain (`ACTION_SEND`).
- Tautan **Semua Transaksi** untuk kembali ke tab Transaksi.

### 9. Profil dan Bantuan
- Informasi akun, saldo aktif, dan target kiriman berikutnya.
- **Edit Profil** (ubah nama lengkap).

## Teknologi
- **Bahasa dan UI:** Kotlin, XML (View Binding). Tanpa Jetpack Compose, ViewModel, atau Repository pattern.
- **Library:** Volley 1.2.1, Gson 2.13.2, Picasso 2.71828, ViewPager2 1.1.0, Material Components.
- **Backend:** PHP + MySQL (XAMPP).
- **SDK:** minSdk 29, targetSdk 37. 

## Struktur Folder
```
SPPGTenggilis_NMP_UAS/
├── android/            # project Android Studio (Kotlin + XML)
│   └── app/src/main/
│       ├── java/com/studentubaya/sppg_tenggilis/   # Activity, Fragment, Adapter, model
│       └── res/                                     # layout, drawable, values
├── backend/            # web service PHP + uas_nmp.sql
└── Aset/               # aset desain (logo, ikon, tema Material)
```

## Deklarasi Penggunaan AI

Claude: Membantu mengatur base64(kamera), membantu desain xml, membantu debugging error
Stich: Membantu desain UI
Antigravity: membantu debugging erro, membantu desain xml