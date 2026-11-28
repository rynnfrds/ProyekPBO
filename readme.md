# Duelivra

Aplikasi desktop Java Swing untuk mencatat tugas kuliah dan proyek: satu tempat untuk
mengelola komitmen (deadline, bobot, estimasi), memantau beban, dan menuntaskan pekerjaan
sampai jadi hasil.

Nama **Duelivra** = **Due** (tenggat, tanggung jawab, komitmen) + **Deliver**
(menyelesaikan pekerjaan dan memberi hasil).

## Menjalankan

Butuh JDK 17 atau lebih baru (diuji dengan JDK 26 memakai `--release 17`).

```bash
# kompilasi seluruh sumber ke folder out
javac --release 17 -Xlint:all -d out $(find src -name '*.java')

# jalankan aplikasi
java -cp out Main
```

Di Windows (CMD/PowerShell) perintah kompilasinya:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | Set-Content daftar.txt
javac --release 17 -Xlint:all -d out "@daftar.txt"
java -cp out Main
```

## Uji skenario

Harness uji menjalankan lima belas skenario T-01..T-15 dari PRD tanpa membuka GUI.

```bash
java -Dfile.encoding=UTF-8 -cp out uji.UjiSkenario
```

Keluaran yang diharapkan:

```
Ringkasan: 15 lulus, 0 gagal.
```

## Tangkap layar

Skrip ini membuka setiap layar lalu menggambar isinya ke PNG di `dokumentasi/gambar`,
tanpa perlu jendela aplikasi tampil di depan layar.

```bash
java -Dfile.encoding=UTF-8 -cp out uji.TangkapLayar
```

Hasilnya enam berkas di `dokumentasi/gambar`:

| Berkas | Isi |
| --- | --- |
| `01-menu-utama.png` | menu utama: rel ruang kerja, peringatan beban, tabel tugas |
| `02-detail-tugas.png` | detail tugas kelompok beserta tab anggota |
| `03-form-ruang-kerja.png` | form ruang kerja baru |
| `04-form-tugas.png` | form tugas baru |
| `05-menu-urut-deadline.png` | menu utama setelah urutan diganti ke deadline |
| `06-detail-subtask.png` | detail tugas biasa dengan subtask dan centang |

## Isi program

```
src/
  Main.java                 titik masuk, menyiapkan service + data contoh
  model/                    entitas domain
    RuangKerja (abstract)   -> Proyek, MataKuliah
    Tugas (abstract)        -> TugasBiasa, TugasBerulang, TugasKelompok
    Subtask, RiwayatStatus, Pengguna, StatusTugas, Konstanta
    Pengingat (interface)
  aksi/                     pola Command untuk undo/redo
    Aksi (interface), AksiTambahTugas, AksiHapusTugas, AksiSelesaikanTugas
    RiwayatAksi             tumpukan undo/redo berbasis Deque
  strategi/                 pola Strategy untuk urutan tugas
    StrategiPrioritas (interface), UrutDeadline, UrutBobot, UrutSkorPrioritas
  repository/               akses data
    RuangKerjaRepository (interface), MemoriRuangKerjaRepository
  service/                  aturan bisnis
    TugasService, AnalisisBeban, DataContoh
  exception/                TodoException (checked) sebagai induk
    BatasTugasTerlampauiException, DeadlineTidakValidException,
    RuangKerjaTidakDitemukanException, TugasBelumLengkapException,
    InputTidakValidException (unchecked)
  gui/                      lapisan Swing, tanpa logika bisnis di handler
    MenuUtamaFrame, FormRuangKerja, FormTugas, FormDetailTugas
    Gaya, Ikon                       palet, tipografi, dan ikon yang digambar sendiri
    Kotak, TombolKotak, Bilah         komponen dasar bergaya blok dengan bayangan
    TabBlok, PilihanBlok, Centang     pemilih jenis dan tab
    KartuRuangKerja, RendererTugas, TabelGaya, Gulir
    TabelTugasModel, TabelSubtaskModel, TabelAnggotaModel, TabelRiwayatModel
    huruf/                    berkas font Archivo Black, Barlow, Space Mono
  uji/                      harness uji dan penangkap layar
```

## Fitur

- Ruang kerja berjenis Proyek atau MataKuliah dengan kode unik.
- Tugas biasa, berulang, dan kelompok, lengkap dengan bobot 1-5 dan estimasi jam.
- Subtask dengan centang, deadline subtask tidak boleh melewati deadline induk.
- Status tugas: belum dikerjakan, sedang dikerjakan, selesai, tercatat di riwayat.
- Penyelesaian ditolak bila subtask atau bagian anggota kelompok belum selesai.
- Tugas berulang dibuat ulang otomatis; pembuatannya ikut dibatalkan saat undo.
- Batas tugas aktif: Proyek 10, MataKuliah SKS x 2.
- Tiga cara mengurutkan tugas: deadline, bobot, skor prioritas.
- Undo dan redo untuk tambah, hapus, serta selesaikan tugas.
- Peringatan beban saat lebih dari tiga deadline jatuh di tanggal yang sama.
- Pengingat untuk tugas terlambat dan deadline besok.
- Progres tiap ruang kerja dan data contoh saat aplikasi dibuka.

## Catatan

- Yang dikerjakan adalah fitur wajib F-01 sampai F-15. Fitur opsional F-16 (simpan/muat
  berkas), F-17 (ekspor laporan), dan F-18 (dashboard) belum dikerjakan.
- Semua data disimpan di memori; aplikasi selalu mulai dari data contoh.
- Tanggal selalu ditulis `dd-MM-yyyy`.
- Tampilan memakai font Archivo Black, Barlow, dan Space Mono yang ikut di `src/gui/huruf`,
  jadi bentuknya sama di komputer lain tanpa perlu memasang font.
