# InvoiceApp - Aplikasi Manajemen Invoice

InvoiceApp adalah sebuah aplikasi desktop berbasis Java yang digunakan untuk mengelola data pelanggan (customers) dan faktur/tagihan (invoices) secara efisien. Aplikasi ini mendukung pembuatan invoice baru, pemantauan status pembayaran (seperti PAID, UNPAID, dan OVERDUE), serta pengelolaan pelanggan dengan perhitungan piutang secara otomatis.

## 🚀 Fitur yang Tersedia

- **Otentikasi**: Login dan Registrasi pengguna secara aman menggunakan enkripsi password.
- **Dashboard Interaktif**: Menampilkan ringkasan total tagihan, jumlah invoice yang lunas, dan yang melewati batas waktu (overdue).
- **Manajemen Customer**: Melihat daftar customer, mencari customer, serta melihat total piutang per customer berdasarkan invoice mereka.
- **Manajemen Invoice**:
  - Membuat invoice baru.
  - Mengubah data invoice.
  - Menandai invoice sebagai telah dibayar (Mark as Paid).
  - Melakukan pencarian dan penyaringan data invoice (berdasarkan status dan tanggal).
- **Keamanan Data**: Menggunakan metode *hashing* untuk melindungi password pengguna (jBcrypt).

## 🛠 Technology Stack & Library

- **Bahasa Pemrograman**: Java (JDK 17)
- **Framework UI**: JavaFX 17 (`javafx-controls`, `javafx-fxml`)
- **Database**: MySQL Server
- **Build Tool**: Maven
- **Dependencies (Libraries)**:
  - `mysql-connector-java` (8.0.33) - Driver koneksi ke database MySQL.
  - `jbcrypt` (0.4) - Library hashing password yang sangat aman.

## 📁 Arsitektur & Struktur File

Aplikasi ini dibangun menggunakan arsitektur **MVC (Model-View-Controller)** yang dikombinasikan dengan pattern **DAO (Data Access Object)** untuk memisahkan interaksi database dengan antarmuka UI.

```text
src/main/
├── java/com/invoiceapp/
│   ├── Launcher.java             # Entry point utama aplikasi (Workaround untuk JavaFX jar)
│   ├── Main.java                 # Inisialisasi JavaFX dan Start Application
│   ├── controllers/              # Berisi kelas Controller untuk UI (FXML) dan logika antar layar
│   │   ├── LoginController.java
│   │   ├── InvoicesController.java
│   │   └── ... (Controller lainnya)
│   ├── models/                   # Berisi representasi entitas data (POJO)
│   │   ├── User.java
│   │   ├── Customer.java
│   │   └── Invoice.java
│   ├── dao/                      # Berisi logika kueri SQL ke Database (Data Access Object)
│   │   ├── UserDao.java
│   │   ├── CustomerDao.java
│   │   └── InvoiceDao.java
│   └── utils/                    # Kelas utilitas bantuan global
│       ├── DatabaseConnection.java
│       └── Session.java
└── resources/com/invoiceapp/views/
    └── *.fxml                    # File desain antarmuka pengguna (FXML)
```

## 🗄 Database Schema

Aplikasi ini dikonfigurasi untuk database MySQL (`invoice_db`) yang memiliki skema 4 tabel utama (berdasarkan `init_db.sql`):

1. **`users`**: Tabel kredensial akun pengguna/admin.
   - Kolom: `id`, `username`, `password` (disimpan dalam bentuk *hash* bcrypt), `created_at`
2. **`customers`**: Tabel daftar klien/pelanggan.
   - Kolom: `id`, `name`, `contact`, `email`, `created_at`
3. **`invoices`**: Tabel daftar tagihan yang ditautkan langsung ke pelanggan.
   - Kolom: `id`, `invoice_number`, `customer_id` (Foreign Key ke customers), `amount`, `issued_date`, `due_date`, `status`, `created_at`
4. **`activity_logs`**: Tabel riwayat aktivitas dan *tracking* perubahan pada invoice.
   - Kolom: `id`, `invoice_id` (Foreign Key), `action_type`, `description`, `timestamp`

## ⚙️ Cara Setup Project

1. **Persiapan Database**:
   - Pastikan MySQL Server telah terpasang dan berjalan di perangkat Anda.
   - Eksekusi file skema database `init_db.sql` yang terletak di *root folder* ke dalam sistem MySQL Anda untuk membentuk database beserta tabel-tabelnya.
2. **Konfigurasi Koneksi Aplikasi**:
   - Buka file `src/main/java/com/invoiceapp/utils/DatabaseConnection.java`.
   - Modifikasi konstanta `DB_URL`, `USER`, dan `PASS` agar cocok dengan port dan kredensial akses di MySQL lokal Anda.
3. **Download Dependencies**:
   - Jika Anda menggunakan terminal, jalankan perintah Maven berikut di direktori root aplikasi (sejajar dengan file `pom.xml`):
     ```bash
     mvn clean install
     ```

## ▶️ Cara Run Aplikasi

Terdapat beberapa cara untuk menjalankan aplikasi ini:
1. **Menggunakan Maven Plugin (Rekomendasi)**:
   Di terminal (dalam root project), jalankan:
   ```bash
   mvn javafx:run
   ```
2. **Menggunakan IDE (IntelliJ / Eclipse)**:
   - Pastikan Anda mengatur project SDK/Language level ke Java 17.
   - Cari dan klik *Run* (tombol "Play") pada file kelas `com.invoiceapp.Launcher.java`.

## 🧪 Cara Test Aplikasi

Saat ini, pengujian difokuskan pada skenario **Manual Testing / E2E (End-to-End)**:
1. Nyalakan aplikasi.
2. Tes Registrasi: Buat satu akun pengguna baru melalui antarmuka aplikasi.
3. Tes Autentikasi: Login menggunakan akun yang barusan Anda buat.
4. Tes Fitur:
   - Akses tab **Customers**, coba tambahkan atau cari data fiktif.
   - Beralih ke tab **Invoices**, klik 'New Invoice', lengkapi isian form yang ada, simpan dan periksa apakah invoice tersebut masuk ke database dengan menekan tombol Refresh tabel.
   
*(Untuk Pengembang: Karena arsitektur DAO sudah diterapkan, project ini sepenuhnya siap jika kelak ingin ditambahkan Automated Unit Test menggunakan library seperti **JUnit 5** di direktori `src/test/java`.)*