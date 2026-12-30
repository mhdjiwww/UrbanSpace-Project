# 🏢 Urban Space / NUGAS Space (Java EE 7 + JSP/Servlet + Tomcat + MySQL)

**Urban Space (NUGAS Space)** adalah aplikasi web *study space & collaborative workspace booking* yang memudahkan mahasiswa dalam mengecek ketersediaan meja secara *real-time* melalui denah interaktif, melakukan reservasi ruang belajar maupun *Meeting Room*, menukarkan poin *rewards*, serta mengunduh *official invoice*.

Proyek ini merupakan hasil adaptasi dari **Tugas Besar Pemrograman Web (Laravel 12)** ke **Tugas Besar Mata Kuliah Pemrograman Berorientasi Objek (PBO) — Kelompok 7** menggunakan arsitektur **MVC Klasik Java EE 7 (Model, DAO, Filter, Servlet, JSP/JSTL)** di **NetBeans (Java with Ant)** dengan server **Apache Tomcat** dan database **MySQL**.

---

## ✨ Fitur Utama Aplikasi

### 👨‍🎓 Modul Pelanggan (Customer)
* **Autentikasi Multi-Role & Session:** Registrasi akun mahasiswa, login terpisah untuk *Customer* dan *Staff*, serta manajemen sesi menggunakan `HttpSession`.
* **Denah Interaktif Real-Time (88 Unit):** Visualisasi ketersediaan **85 Individual Desk** dan **3 Meeting Room (`MR-1` s/d `MR-3`)** di Lantai 1 & Lantai 2 (Zona *Non-Smoking* & *Smoking Indoor*) berdasarkan filter tanggal, jam mulai (`08.00–17.00 WIB`), dan durasi.
* **Reservasi Anti *Double-Booking* & Auto-Assign:** Validasi bentrok jadwal berbasis irisan waktu dengan transaksi JDBC, otomatis memilihkan unit kosong jika memesan tanpa lewat denah, serta pengisian otomatis nama & email akun.
* **UrbanSpace Rewards (Tukar Poin & Cashback 10%):** Potongan harga menggunakan saldo poin (`1 Poin = Rp50`) dan perolehan *cashback* poin `10%` setelah pembayaran diverifikasi staf.
* **Konfirmasi, Official Invoice, & Notifikasi:** Bukti reservasi siap cetak/PDF, kode *QR Check-In*, kirim rincian tiket ke email, riwayat pemesanan, serta pusat notifikasi status pembayaran.

### 🛡️ Modul Administrator / Staff
* **Proteksi Filter Khusus Staff:** Seluruh halaman dan endpoint `/admin/*` dilindungi oleh `@WebFilter` (`StaffFilter.java`).
* **Dashboard Analitik & Manajemen Inventaris 88 Unit:** Pemantauan statistik okupansi, estimasi pendapatan maksimal per jam, pembaruan tarif sewa & fasilitas, pengaturan status fisik unit (*Available*, *Occupied*, *Maintenance*), serta tampilan denah mode Admin.
* **Manajemen & Verifikasi Transaksi:** Rekapitulasi pendapatan terverifikasi (*Cash* vs *Non-cash*), verifikasi pembayaran anti-bentrok jadwal, pencairan poin otomatis ke pelanggan, pembatalan pesanan, monitoring unit per jam, dan **Export Laporan CSV**.

---

## 🛠️ Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| **Java EE 7 Web (Servlet, JSP, JSTL, Filter)** | Backend OOP & Controller (`javax.servlet.*`, `@WebServlet`, `@WebFilter`) |
| **Apache Tomcat** | Servlet Container / Web Server lokal |
| **NetBeans (Java with Ant)** | IDE & Build System |
| **MySQL (`urbanspace`) + JDBC** | Relational Database & akses data via `DBConnection` + `DAO` (`PreparedStatement`) |
| **Tailwind CSS (build Vite) + Vanilla JS** | Tampilan UI responsif & interaktivitas denah 88 unit (diambil ulang dari proyek Laravel) |

---

## 📂 Struktur Proyek Java (NetBeans Ant)

```text
UrbanSpace-Project/
├── database/
│   └── urbanspace.sql                        # Skema 4 tabel MySQL + data awal (2 user & 88 unit ruang)
├── src/java/
│   ├── config/
│   │   └── DBConnection.java                 # Koneksi JDBC ke MySQL (siap uji via Run File)
│   ├── model/
│   │   ├── User.java                         # Entitas pengguna (customer / staff) + helper isStaff()
│   │   ├── Space.java                        # Entitas 88 unit meja & Meeting Room
│   │   ├── Booking.java                      # Entitas transaksi reservasi & helper status/kalkulasi
│   │   └── BookingNotification.java          # Entitas notifikasi aktivitas booking pengguna
│   ├── dao/
│   │   ├── UserDAO.java                      # Query CRUD users (Edmund)
│   │   ├── SpaceDAO.java                     # Query CRUD spaces & cek ketersediaan (Jiwa)
│   │   ├── BookingDAO.java                   # Query CRUD bookings & transaksi/poin (Yusril)
│   │   └── NotificationDAO.java              # Query CRUD notifikasi booking (Irfan)
│   ├── filter/
│   │   ├── AuthFilter.java                   # Proteksi halaman customer yang wajib login
│   │   └── StaffFilter.java                  # Proteksi /admin/* khusus role staff/admin
│   └── servlet/
│       ├── BerandaServlet.java               # Halaman beranda (Edmund)
│       ├── AuthServlet.java                  # Login, Register, Logout (Edmund)
│       ├── SpaceServlet.java                 # Denah interaktif & JSON availability (Jiwa)
│       ├── BookingServlet.java               # Reservasi, tukar poin, & pembayaran (Yusril)
│       ├── ConfirmationServlet.java          # Invoice, riwayat booking, & notifikasi (Irfan)
│       └── AdminServlet.java                 # Dashboard inventaris (Jiwa) & transaksi (Yusril)
├── web/
│   ├── assets/
│   │   ├── build/                            # CSS & JS hasil build Vite (app-*.css, app-*.js)
│   │   ├── css/Fasilitas.css                 # Styling khusus kanvas denah 2 lantai
│   │   ├── images/                           # logo-urbanspace.png, default-avatar.svg
│   │   └── js/                               # Script interaktif & Fetch AJAX per halaman
│   ├── META-INF/context.xml                  # Context path: /UrbanSpace-Project
│   └── WEB-INF/views/
│       ├── layouts/head.jsp                  # Tag <head>, Fonts, Icons, CSS/JS global
│       ├── partials/                         # navbar.jsp, footer.jsp, floorplan.jsp
│       ├── pages/                            # beranda, login, fasilitas, reservasi, konfirmasi, riwayat-booking
│       └── admin/                            # dashboard.jsp, denah.jsp, transaksi.jsp
└── .gitignore                                # Abaikan build/, dist/, nbproject/private/
```

---

## ✅ Status Fondasi Bersama (Sudah Selesai & Siap Push)

- [x] `database/urbanspace.sql` (skema 4 tabel MySQL + seed 2 akun & 88 unit ruang)
- [x] `web/assets/` (CSS, JS, `logo-urbanspace.png`, `default-avatar.svg`)
- [x] `web/WEB-INF/views/` lengkap (layout, 3 partials, 6 halaman customer, 3 halaman admin)
- [x] `src/java/config/DBConnection.java`
- [x] `src/java/model/` (`User`, `Space`, `Booking`, `BookingNotification`)
- [x] `src/java/filter/` (`AuthFilter`, `StaffFilter`)
- [x] `.gitignore`

---

## 🚀 Cara Menjalankan Proyek (Untuk Anggota Tim)

### 1. Import Database MySQL
1. Nyalakan **MySQL** (via XAMPP / Laragon).
2. Buka **phpMyAdmin** (`http://localhost/phpmyadmin`).
3. Masuk ke tab **Import**, pilih file `database/urbanspace.sql`, lalu klik **Import / Go**.
4. Database `urbanspace` beserta 4 tabel dan 88 unit ruang akan dibuat otomatis.

### 2. Buka Proyek & Cek Library di NetBeans
1. Buka NetBeans → **File → Open Project** → pilih folder `UrbanSpace-Project`.
2. Pastikan library `.jar` berikut terpasang di **Libraries → Add JAR/Folder** *(disarankan ditaruh di folder `lib/` dalam proyek agar path tidak error di laptop berbeda)*:
   * `mysql-connector-java-8.0.27.jar` *(wajib)*
   * `jstl-1.2.jar` *(wajib untuk tag `<c:...>` dan `<fmt:...>` di JSP)*
   * `gson-2.x.jar` *(disarankan, untuk response JSON `/fasilitas/availability`)*
   * `jbcrypt-0.4.jar` *(opsional/disarankan, untuk hashing password)*
3. Cek **Project Properties → Sources → Source/Binary Format**, pastikan sesuai versi JDK yang digunakan **Apache Tomcat** kamu.

### 3. Uji Koneksi Database
1. Sesuaikan `PASSWORD` di `src/java/config/DBConnection.java` jika MySQL kamu memakai password.
2. Klik kanan `DBConnection.java` → **Run File** (`Shift + F6`).
3. Pastikan muncul output: `Koneksi ke database urbanspace BERHASIL!`.

### 4. Jalankan Aplikasi
Klik **Run** (`F6`) di NetBeans. Aplikasi berjalan di:
```text
http://localhost:8080/UrbanSpace-Project/
```
*(Semua link & aset di JSP wajib menggunakan `${pageContext.request.contextPath}` agar path tetap benar.)*

---

## 🔑 Akun Demo Default (`urbanspace.sql`)

| Role | Email | Password Awal | Hak Akses |
|---|---|---|---|
| **Staff / Admin** | `admin@gmail.com` | `AdminUrban#2026` | Dashboard Admin, Edit Inventaris, Denah Admin, Verifikasi Transaksi & Export CSV |
| **Customer** | `customer@urbanspace.test` | `Customer12345!` | Pilih Meja Denah, Reservasi, Tukar Poin, Simulasi Bayar, Invoice & Riwayat |

> **Catatan:** Password di `urbanspace.sql` masih *plain-text* untuk mempermudah pengujian awal. Saat **Edmund** menerapkan hashing (jBCrypt / SHA-256) di `AuthServlet` & `UserDAO`, sesuaikan juga password kedua akun di database.

---

## 🗄️ Kesepakatan Struktur Database & Nilai Status (Wajib Seragam!)

```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : "memesan"
    SPACES ||--o{ BOOKINGS : "unit_dipesan"
    USERS ||--o{ BOOKING_NOTIFICATIONS : "menerima"
    BOOKINGS ||--o{ BOOKING_NOTIFICATIONS : "memicu"
```

| Kolom | Nilai yang Disepakati | Keterangan |
|---|---|---|
| `users.role` | `customer` / `staff` | Penentu hak akses pelanggan vs admin |
| `spaces.category` | `Individual Desk` / `Meeting Room` | Kategori 85 meja individu & 3 ruang rapat |
| `spaces.floor` | `Lantai 1 - Non-Smoking` / `Lantai 2 - Non-Smoking` / `Lantai 2 - Smoking Indoor` | Lokasi lantai & zona ruangan |
| `spaces.status` | `available` / `occupied` / `maintenance` | Status fisik meja dari Dashboard Admin |
| `bookings.payment_method` | `cash` / `noncash` | Metode bayar di tempat vs digital |
| `bookings.status` | `pending_payment` | Pesanan baru dibuat, belum dibayar |
| `bookings.status` | `waiting_verification` | Pembayaran non-cash disimulasikan, menunggu verifikasi Admin |
| `bookings.status` | `verified` | Sudah diverifikasi Admin (lunas, terkunci, poin bertambah) |
| `bookings.status` | `cancelled` | Pesanan dibatalkan/kedaluwarsa (kursi kembali tersedia) |
| `booking_notifications.type` | `info` / `warning` / `success` | Warna indikator notifikasi |

**Kesepakatan Session Login:**
Saat login berhasil, `AuthServlet` wajib menyimpan objek `model.User` ke session dengan key **`"user"`**:
```java
HttpSession session = request.getSession(true);
session.setAttribute("user", user);
```

---

## 🔗 Daftar Endpoint Servlet

| Method | URL Pattern | Filter | Servlet | Penanggung Jawab |
|---|---|---|---|---|
| `GET` | `/`, `/beranda` | — | `BerandaServlet` | **Edmund** |
| `GET` / `POST` | `/login` | — | `AuthServlet` | **Edmund** |
| `POST` | `/register`, `/logout` | — | `AuthServlet` | **Edmund** |
| `GET` | `/fasilitas` | — | `SpaceServlet` | **Jiwa** |
| `GET` | `/fasilitas/availability` | — | `SpaceServlet` *(JSON)* | **Jiwa** |
| `GET` | `/admin/dashboard`, `/admin/denah` | `StaffFilter` | `AdminServlet` | **Jiwa** |
| `POST` / `PUT` | `/admin/spaces/*` | `StaffFilter` | `AdminServlet` | **Jiwa** |
| `GET` / `POST` | `/reservasi`, `/reservasi/*/pay` | `AuthFilter` | `BookingServlet` | **Yusril** |
| `GET` | `/admin/transaksi`, `/admin/transaksi/export` | `StaffFilter` | `AdminServlet` | **Yusril** |
| `POST` / `PATCH` | `/admin/transaksi/*/verify`, `/cancel` | `StaffFilter` | `AdminServlet` | **Yusril** |
| `GET` | `/konfirmasi`, `/riwayat-booking` | `AuthFilter` | `ConfirmationServlet` | **Irfan** |
| `POST` / `PATCH` | `/konfirmasi/notifications/*` | `AuthFilter` | `ConfirmationServlet` | **Irfan** |

---

## 👥 Pembagian Tugas Detail per Anggota (Kelompok 7)

Seluruh halaman JSP dan file Model dasar sudah tersedia — setiap anggota berfokus mengerjakan **pengembangan OOP di Model (jika perlu), `DAO`, dan `Servlet`** sesuai modul masing-masing yang sama dengan pembagian Pemrograman Web sebelumnya.

---

### 👤 1. Muhammad Yusril Malakaini
**Modul:** **Booking, Payment, Rewards Redeem (`/reservasi`), & Manajemen Transaksi Admin (`/admin/transaksi`)**  
**Branch:** `fitur-transaksi-yusril`

* **File yang Dikerjakan:**
  * `model/Booking.java` *(+ opsi OOP: interface `PaymentProcessor` dengan implementasi `CashPayment` & `NonCashPayment`)*
  * `dao/BookingDAO.java`
  * `servlet/BookingServlet.java`
  * `servlet/AdminServlet.java` *(bagian transaksi, verifikasi, pembatalan, export CSV)*
  * Integrasi data JSP: `pages/reservasi.jsp` (`window.RESERVASI_DATA`) & `admin/transaksi.jsp` (`window.ADMIN_TRANSAKSI_DATA`)
* **Rincian Tugas Backend:**
  - [ ] **Simpan Transaksi Baru (`POST /reservasi`):** validasi unit wajib dipilih, jam operasional (`08.00–17.00 WIB`), tanggal tidak lewat, status fisik `spaces` harus `available`, serta anti *double-booking* (cek irisan waktu di `bookings`).
  - [ ] **Tukar Poin & Transaksi DB:** hitung potongan poin (`1 Poin = Rp50`), kurangi saldo poin `users` secara aman dalam transaksi JDBC (`conn.setAutoCommit(false)`), dan buat notifikasi awal *"Menunggu Pembayaran"*.
  - [ ] **Pembayaran Non-Cash:** ubah status `pending_payment` → `waiting_verification` pada endpoint `/reservasi/{code}/pay`.
  - [ ] **Statistik, Filter & Pencarian `/admin/transaksi`:** hitung total transaksi, pending, verified, pendapatan terverifikasi, serta rekap Cash vs Non-cash dari MySQL.
  - [ ] **Verifikasi Anti-Bentrok & Refund Poin:** saat verifikasi (`verified`), batalkan pesanan pending lain yang bentrok, catat `verified_at`, tambah cashback poin 10% ke `users`, dan buat notifikasi *"Pembayaran Terverifikasi"*. Saat batal (`cancelled`), kembalikan poin yang sudah terpotong secara idempoten.
  - [ ] **Monitoring 88 Unit & Export CSV:** sediakan data monitoring per tanggal/jam serta endpoint `/admin/transaksi/export` untuk unduh laporan `.csv`.

---

### 👤 2. Muhammad Jiwa
**Modul:** **Katalog Ruangan, Denah Interaktif 88 Unit (`/fasilitas`, `/admin/denah`), & Admin Room Management (`/admin/dashboard`)**  
**Branch:** `fitur-katalog-admin-jiwa`

* **File yang Dikerjakan:**
  * `model/Space.java` *(+ opsi OOP: inheritance/polymorphism `IndividualDesk` & `MeetingRoom` yang mewarisi `Space`)*
  * `dao/SpaceDAO.java`
  * `servlet/SpaceServlet.java`
  * `servlet/AdminServlet.java` *(bagian dashboard inventaris, denah admin, & update ruang)*
  * Integrasi data JSP: `pages/fasilitas.jsp`, `admin/dashboard.jsp` (`window.ADMIN_DASHBOARD_CONFIG`), & `admin/denah.jsp`
* **Rincian Tugas Backend:**
  - [ ] **Query Inventaris di `SpaceDAO.java`:** ambil seluruh 88 unit dari tabel `spaces`, hitung metrik *Total*, *Available*, *Occupied*, *Maintenance*, jumlah per kategori, dan potensi pendapatan per jam.
  - [ ] **Endpoint Real-Time Denah (`GET /fasilitas/availability`):** kirim JSON status ke-88 unit berdasarkan parameter `date`, `start_time`/`hour`, dan `duration` dengan menggabungkan status fisik `spaces` dan irisan jadwal di tabel `bookings`.
  - [ ] **Manajemen Inventaris `/admin/dashboard`:** kirim `spacesJson` dan statistik ke `admin/dashboard.jsp`, serta tangani aksi:
    - edit detail unit (nama, tarif/jam, status, fasilitas) via `/admin/spaces/{id}`,
    - ubah status cepat unit via `/admin/spaces/{id}/status`,
    - tombol *"Set Semua Unit Tersedia"* via `/admin/spaces/set-all-available`.
  - [ ] **Integrasi Denah Mode Customer & Admin:** pastikan `/fasilitas` meneruskan unit terpilih ke `/reservasi`, dan `/admin/denah` menampilkan detail unit & info booking aktif.

---

### 👤 3. Edmundt Jonathan
**Modul:** **Autentikasi (`Login`/`Register`/`Logout`), Filter Role, Beranda (`/`), & Profile Session**  
**Branch:** `fitur-auth-beranda-edmund`

* **File yang Dikerjakan:**
  * `model/User.java` *(encapsulation, validasi, & helper password hash)*
  * `dao/UserDAO.java`
  * `servlet/BerandaServlet.java`
  * `servlet/AuthServlet.java`
  * `filter/AuthFilter.java` & `filter/StaffFilter.java` *(sudah ada kerangkanya, pastikan selaras)*
  * Integrasi data JSP: `pages/beranda.jsp`, `pages/login.jsp`, & `web/index.html` (redirect ke `/beranda`)
* **Rincian Tugas Backend:**
  - [ ] **Beranda (`BerandaServlet`):** tampilkan `pages/beranda.jsp` (dan opsional ambil harga dasar `Individual Desk` & `Meeting Room` dinamis dari tabel `spaces`).
  - [ ] **Registrasi (`POST /register`):** validasi input (nama, email unik, password minimal 8 karakter & konfirmasi cocok), simpan user baru ke tabel `users` dengan `role = 'customer'` dan `points = 0`, lalu kirim pesan sukses ke `login.jsp`.
  - [ ] **Login (`POST /login`):** verifikasi email & password dari tabel `users` (disarankan menggunakan `jBCrypt` atau `SHA-256`), cek kecocokan tab role (*Customer* vs *Staff*), simpan `User` ke `session.setAttribute("user", user)`, dan arahkan `staff` → `/admin/dashboard`, `customer` → `/beranda`.
  - [ ] **Logout (`POST /logout`):** panggil `session.invalidate()` dan redirect ke `/beranda` atau `/login`.
  - [ ] **Redirect Root:** ganti isi `web/index.html` agar langsung mengarah ke `/beranda` (supaya tidak muncul halaman bawaan NetBeans *"TODO write content"*).

---

### 👤 4. Irfan Satrio Yudanto
**Modul:** **Official Invoice, Riwayat Booking, & Notifikasi (`/konfirmasi`, `/riwayat-booking`)**  
**Branch:** `fitur-invoice-irfan`

* **File yang Dikerjakan:**
  * `model/BookingNotification.java` *(sudah ada, lengkapi helper jika perlu)*
  * `dao/NotificationDAO.java`
  * `servlet/ConfirmationServlet.java`
  * Integrasi data JSP: `pages/konfirmasi.jsp` (`window.bookingPageData`) & `pages/riwayat-booking.jsp`
* **Rincian Tugas Backend:**
  - [ ] **Invoice Resmi (`GET /konfirmasi`):** ambil booking milik user login berdasarkan parameter `code` (atau booking terbaru jika tidak ada parameter) beserta relasi `Space`, lalu kirim `bookingJson` ke `konfirmasi.jsp`.
  - [ ] **Tab Riwayat & Notifikasi di `/konfirmasi`:** kirim `bookingsJson`, `notificationsJson`, dan `userPoints` ke `window.bookingPageData` agar tab Invoice, Riwayat, dan Notifikasi langsung sinkron.
  - [ ] **Halaman Riwayat Booking (`GET /riwayat-booking`):** query daftar reservasi milik user login dengan filter `status` (`all`, `active`, `pending`, `completed`, `cancelled`) dan `search` (kode booking / nama meja), serta hitung `totalBookings`, `verifiedHours`, dan `userPoints`.
  - [ ] **Tandai Notifikasi Dibaca:** buat endpoint untuk menandai satu notifikasi (`/konfirmasi/notifications/{id}/read`) maupun seluruh notifikasi (`/konfirmasi/notifications/read-all`) menjadi `is_read = 1` dan isi `read_at`.

---

## 6. Aturan Kerja Git Tim & Urutan Integrasi

1. **Setup Awal Setelah `git pull` / `git clone`:**
   * Nyalakan MySQL, import `database/urbanspace.sql` di phpMyAdmin.
   * Pastikan library `.jar` terhubung dengan benar di NetBeans.
   * Jalankan `DBConnection.java` (*Run File*) untuk memastikan koneksi berhasil.
2. **Gunakan Branch Terpisah:**
   * Yusril: `fitur-transaksi-yusril`
   * Jiwa: `fitur-katalog-admin-jiwa`
   * Edmund: `fitur-auth-beranda-edmund`
   * Irfan: `fitur-invoice-irfan`
3. **Menghindari Konflik File Bersama:**
   * Pada **`AdminServlet.java`**: **Jiwa** mengerjakan bagian atas (dashboard, denah, spaces); **Yusril** mengerjakan bagian bawah (transaksi, verify, cancel, export CSV). *(Alternatif: pisah menjadi `AdminSpaceServlet.java` dan `AdminTransactionServlet.java`.)*
   * Jangan commit folder `build/`, `dist/`, dan `nbproject/private/` (sudah diatur di `.gitignore`).
4. **Urutan Merge ke Branch Utama:**
   1. **Edmund** (`UserDAO`, `AuthServlet`, `BerandaServlet`) & **Jiwa** (`SpaceDAO`, `SpaceServlet`, `AdminServlet` bagian ruang).
   2. **Yusril** (`BookingDAO`, `BookingServlet`, `AdminServlet` bagian transaksi).
   3. **Irfan** (`NotificationDAO`, `ConfirmationServlet`) untuk pengujian alur penuh dari login hingga invoice & notifikasi.
