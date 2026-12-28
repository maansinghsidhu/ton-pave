# Kebijakan Privasi — TonPave

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontak:** maanindersinghsidhu@gmail.com

## 1. Penyimpanan Data Utamakan Lokal (Local-First)
TonPave menyimpan estimasi jalan masuk, prasetel campuran quarry, dan pengaturan profil kontraktor secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Perhitungan inti aspal, kerikil, dan pengangkutan berjalan 100% offline tanpa akun.

## 2. Sinkronisasi Cloud & Masuk Google Opsional
Jika Anda memilih untuk masuk dengan Google di Pengaturan, TonPave menggunakan Otentikasi Firebase (penyewa Identity Platform `ton-pave-kgnan`) dan Cloud Firestore (`ton-pave`) semata-mata untuk menyinkronkan penawaran pengaspalan yang Anda simpan di seluruh perangkat. Data Anda dicakup secara ketat ke ID pengguna yang diautentikasi.

## 3. Pemindai Tiket Timbangan AI Opsional
Saat Anda secara eksplisit memilih foto melalui Android Photo Picker untuk menguraikan tiket timbangan pabrik atau sketsa jalan masuk, gambar yang dipilih dikirim ke Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengekstrak densitas campuran, tarif pabrik, dan dimensi. TonPave tidak pernah meminta penyimpanan latar belakang atau izin kamera.

## 4. Langganan & Penagihan
Pembelian dalam aplikasi dan langganan (`tonpave_pro_monthly`, `tonpave_pro_yearly`, `tonpave_pro_lifetime`) diproses secara aman oleh Google Play Billing. Kami tidak mengumpulkan atau menyimpan detail kartu pembayaran.

## 5. Penghapusan Data
Anda dapat menghapus penawaran yang disimpan di dalam aplikasi kapan saja atau mengirim email ke `maanindersinghsidhu@gmail.com` untuk meminta penghapusan catatan yang disinkronkan ke cloud.