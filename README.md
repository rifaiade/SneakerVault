SneakerVault - Product Summary Manager

I. Judul dan Deskripsi Singkat Proyek
SneakerVault adalah aplikasi Product Information Management berbasis Command Line Interface (CLI). Sesuai dengan TEMA 4: Product Summary Manager, sistem ini dirancang khusus untuk mengelola katalog produk e-commerce, mengindeks produk berdasarkan kategori, serta memiliki sistem sensor otomatis untuk menyaring deskripsi produk dari kata kunci spam/terlarang (seperti barang tiruan/palsu). Program ini dikembangkan murni menggunakan bahasa Java (Pure Java).

II. Anggota Kelompok
1. Rafi Alfarisy Nagisa Putra [L0125061]

2. Muhammad Ade Rifa'i [L0125085]

3. Farrell Luthfi Adriansyah [L0125098]

III. Fitur-fitur utama program
1. Tambah Produk & Sensor Otomatis: Menambahkan produk baru ke katalog sekaligus memvalidasi ID duplikat dan menyaring deskripsi dari kata kunci terlarang secara otomatis.

2. Tampilkan Semua Produk: Menyajikan seluruh daftar barang yang ada di katalog.

3. Cari Produk Berdasarkan ID: Melakukan pencarian instan untuk melihat detail satu produk spesifik.

4. Tampilkan Produk Berdasarkan Kategori: Menampilkan daftar produk yang dikelompokkan (diindeks) berdasarkan kategori tertentu.

5. Tampilkan Semua Kategori: Melihat daftar kategori apa saja yang sudah terdaftar.

6. Urutkan Produk: Menyajikan rekomendasi produk secara efisien berdasarkan Harga Termurah atau Rating Tertinggi

7. Manajemen Kata Terlarang: Memungkinkan pengguna/admin menambahkan kosa kata baru ke dalam daftar forbidden keywords secara dinamis.

IV. Struktur Data & Algoritma yang digunakan
1. Struktur Data HashMap<String, List<Product>> (Katalog Kategori)
Alasan: Digunakan untuk mengindeks produk berdasarkan nama kategori. Dengan HashMap, pencarian kategori memiliki kompleksitas waktu rata-rata O(1). Ini jauh lebih efisien dibandingkan menggunakan satu ArrayList besar yang mengharuskan iterasi O(n) setiap kali ingin menampilkan barang per kategori tertentu.

2. Struktur Data HashMap<String, Product> (Pencarian ID)
Alasan: Digunakan untuk mengecek duplikasi ID saat penambahan produk baru dan fitur Cari Produk by ID. Kompleksitas waktunya adalah O(1), memastikan pencarian instan tanpa harus memindai seluruh katalog.

3. Struktur Data HashSet<String> (Filter Kata Terlarang)
lasan: Digunakan untuk menyimpan daftar kata terlarang. Operasi contains() pada HashSet memiliki kompleksitas O(1) rata-rata. Karena validasi teks mengecek setiap kata di dalam deskripsi, menggunakan HashSet membuat proses sensor berjalan dalam waktu O(k) (dengan k = jumlah kata di deskripsi), menghindari bottleneck O(k * m) jika menggunakan ArrayList.

4. Algoritma Sorting (TimSort via Collections.sort())
Alasan: Digunakan untuk mengurutkan produk berdasarkan harga (Ascending) dan rating (Descending). Implementasi bawaan Java ini menggunakan hibrida Merge Sort dan Insertion Sort dengan kompleksitas waktu terbaik O(n) dan rata-rata/terburuk O(n log n). Sangat efisien untuk menyajikan katalog produk terurut.

V. Panduan Instalasi dan menjalankan program
1. Unduh atau ekstrak berkas source code .java.

2. Buka terminal/command prompt dan arahkan ke direktori tempat file disimpan.

3. Lakukan kompilasi seluruh file Java dengan perintah: javac *.java

4. Jalankan program utama dengan perintah: java Main

5. Gunakan angka pada keyboard untuk menavigasi menu yang muncul di layar.

VI. Library Eksternal
Program ini tidak menggunakan library eksternal pihak ketiga (seperti Maven/Gradle dependencies). Seluruh implementasi struktur data dan sorting hanya memanfaatkan library bawaan standar dari Java (java.util.*) sesuai dengan ketentuan penugasan.
