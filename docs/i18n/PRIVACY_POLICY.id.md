# Kebijakan Privasi — MintLoupe

**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** maanindersinghsidhu@gmail.com  
**Tanggal Efektif:** 27 Desember 2026

## 1. Arsitektur Offline-First & Tanpa Login Paksa
Inti aplikasi MintLoupe berupa kaca pembesar optik, rubrik grading Sheldon 1–70, kalkulator peleburan bullion, dan album spesimen Room lokal berjalan 100% secara offline di perangkat Anda. Tidak diperlukan pendaftaran akun dan aplikasi ini bebas dari SDK iklan pihak ketiga.

## 2. Izin Kamera
`android.permission.CAMERA` digunakan secara eksklusif untuk menampilkan umpan kaca pembesar makro langsung dan mengambil bingkai inspeksi sesuai permintaan. Bingkai kamera tidak pernah diunggah kecuali Anda secara eksplisit memicu inspeksi varietas AI Pro opsional.

## 3. Fitur Cloud Pro Opsional
- **Firebase AI Logic (Gemini 2.5 Flash):** Saat Anda mengetuk *AI Variety &amp; Mint-Mark Check*, bingkai inspeksi dan parameter seri koin yang dipilih dikirim ke Gemini 2.5 Flash untuk mengembalikan diagnostik tanda mint dan titik keausan terstruktur.
- **Google Sign-In &amp; Cloud Firestore Sync Opsional:** Disimpan di bawah akun terisolasi penyewa Anda (`mint-loupe-vec36`) di Cloud Firestore (`mint-loupe`), dilindungi oleh aturan keamanan yang dicakup oleh pemilik.
- **Google Play Billing:** Langganan dan pembelian seumur hidup diproses langsung oleh Google Play.

## 4. Penghapusan Data &amp; Kontak
Anda dapat menghapus spesimen lokal kapan saja di dalam tab Album, keluar (sign out) di Pengaturan, atau meminta penghapusan data cloud lengkap dengan mengirim email ke `maanindersinghsidhu@gmail.com`.
