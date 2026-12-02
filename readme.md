# Duelivra

Duelivra adalah aplikasi to-do list desktop berbasis Java Swing untuk mengatur tugas kuliah dan proyek di luar kuliah. Aplikasi ini dibuat untuk UAS mata kuliah Pemrograman Berorientasi Objek, S1 Informatika UPN "Veteran" Jakarta, semester ganjil 2026/2027.

![Menu utama Duelivra](dokumentasi/gambar/01-menu-utama.png)

## Fitur

- Tugas dikelompokkan ke ruang kerja. Ruang kerja Mata Kuliah menampung paling banyak SKS × 2 tugas aktif, sedangkan Proyek paling banyak 10.
- Ada tiga jenis tugas. Tugas biasa selesai sekali. Tugas berulang otomatis dibuat lagi dengan deadline baru setelah diselesaikan. Tugas kelompok butuh minimal 2 anggota dan baru bisa selesai setelah bagian semua anggota dicentang.
- Tugas bisa dipecah menjadi subtask. Deadline subtask tidak boleh melewati deadline tugasnya, dan tugas tidak bisa diselesaikan selama masih ada subtask yang belum selesai.
- Status tugas berjalan dari belum dikerjakan, sedang dikerjakan, sampai selesai. Setiap perubahan tercatat di riwayat tugas.
- Menambah, menghapus, menyelesaikan, dan membatalkan selesai tugas, serta menghapus ruang kerja, bisa dibatalkan (undo) dan diulang (redo).
- Daftar tugas bisa diurutkan berdasarkan deadline terdekat, bobot tertinggi, atau skor prioritas. Pada urutan skor prioritas, tugas yang terlambat selalu di atas.
- Bilah peringatan muncul kalau ada tanggal dengan lebih dari 3 deadline, atau ada tugas yang terlambat, deadline hari ini, atau deadline besok.
- Setiap ruang kerja menampilkan persentase tugas yang sudah selesai.
- Data tersimpan ke berkas teks dan dimuat lagi saat aplikasi dibuka. Tekan Ctrl+S untuk menyimpan kapan saja. Data juga disimpan otomatis saat jendela ditutup.

## Penyimpanan data

Data disimpan di `Duelivra/duelivra-data.txt` di dalam folder pengguna, misalnya `C:\Users\<nama>\Duelivra\duelivra-data.txt` di Windows. Folder ini dipilih karena selalu bisa ditulisi dan tidak bergantung pada folder tempat aplikasi dijalankan. Lokasi lain bisa dipakai dengan opsi `-Dduelivra.data`:

```
java -Dduelivra.data=data/demo.txt -cp out Main
```

Pada pembukaan pertama berkas belum ada, jadi aplikasi memuat data contoh. Kalau berkas tidak bisa dibaca, aplikasi menampilkan baris yang bermasalah, mengganti nama berkas itu menjadi cadangan (misalnya `duelivra-data.rusak-20261202-153000.txt`), lalu mulai dengan data contoh. Isi berkas berupa teks biasa, satu baris per data. Riwayat undo tidak ikut disimpan.

## Kebutuhan

JDK 17 atau lebih baru. Proyek ini tidak memakai library tambahan.

## Menjalankan aplikasi

### Lewat IDE

1. Buka folder proyek di IntelliJ IDEA atau VS Code (dengan Extension Pack for Java).
2. Pastikan folder `src` terdaftar sebagai source root dan JDK yang dipakai versi 17 atau lebih baru.
3. Jalankan class `Main`.

Jalankan dari folder utama proyek. Kalau berkas huruf di `src/gui/huruf` tidak ikut tersalin ke folder hasil compile, aplikasi membacanya langsung dari folder itu.

### Lewat terminal (PowerShell)

Dari folder utama proyek:

```powershell
$files = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
Copy-Item -Recurse -Force src/gui/huruf out/gui/
java -cp out Main
```

### Lewat terminal (Linux)

Dari folder utama proyek:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
cp -r src/gui/huruf out/gui/
java -cp out Main
```

## Menjalankan uji

Setelah compile dengan salah satu perintah di atas, jalankan:

```
java -cp out uji.UjiSkenario
```

Uji ini menjalankan 22 skenario (T-01 sampai T-22) tanpa membuka GUI. Setiap skenario dicetak sebagai `[LULUS]` atau `[GAGAL]`, dan baris terakhir harus berbunyi:

```
Ringkasan: 22 lulus, 0 gagal.
```

Kalau ada skenario yang gagal, program berhenti dengan exit code 1 dan mencetak daftar skenario yang gagal.

## Struktur package

| Package | Isi |
|---|---|
| `model` | Class domain: `RuangKerja` (abstract) dengan turunan `Proyek` dan `MataKuliah`, `Tugas` (abstract) dengan turunan `TugasBiasa`, `TugasBerulang`, dan `TugasKelompok`, lalu `Subtask`, `RiwayatStatus`, `Pengguna`, enum `StatusTugas`, interface `Pengingat`, `Konstanta`, dan `PemulihTugas` untuk mengembalikan riwayat tersimpan |
| `aksi` | Interface `Aksi`, lima aksi yang bisa dibatalkan (tambah, hapus, selesaikan, dan batalkan selesai tugas, serta hapus ruang kerja), dan `RiwayatAksi` yang menyimpan tumpukan undo dan redo |
| `strategi` | Interface `StrategiPrioritas` dengan tiga cara urut: `UrutDeadline`, `UrutBobot`, `UrutSkorPrioritas` |
| `repository` | Interface `RuangKerjaRepository` dengan dua implementasi, `MemoriRuangKerjaRepository` dan `FileRuangKerjaRepository`, interface `Penyimpan`, dan `FormatBerkas` yang mengubah data menjadi baris teks dan sebaliknya |
| `service` | `TugasService` sebagai pintu GUI untuk mengubah data, `AnalisisBeban` untuk mendeteksi hari padat, dan `DataContoh` |
| `exception` | `TodoException` (checked) dan turunannya untuk pelanggaran aturan bisnis, termasuk `BerkasRusakException` dan `GagalMenyimpanException`, serta `InputTidakValidException` (unchecked) untuk isian yang salah |
| `gui` | Empat layar Swing (menu utama, form ruang kerja, form tugas, detail tugas) beserta komponen tampilannya |
| `uji` | `UjiSkenario` untuk skenario T-01 sampai T-22 dan `TangkapLayar` untuk mengambil gambar layar |

Huruf yang dipakai (Archivo Black, Barlow, dan Space Mono) berlisensi SIL Open Font License. Teks lisensinya ada di `src/gui/huruf`.

## Anggota kelompok

| Nama | NIM | Bagian |
|---|---|---|
| | | |
| | | |
| | | |
