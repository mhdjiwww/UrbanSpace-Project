<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="id">
<head>
    <jsp:include page="/WEB-INF/views/layouts/head.jsp">
        <jsp:param name="title" value="Urban Space - Ideal Untuk Mahasiswa" />
    </jsp:include>
</head>
<body class="bg-white font-['Poppins'] text-slate-800 antialiased">
    <jsp:include page="/WEB-INF/views/partials/navbar.jsp">
        <jsp:param name="active" value="beranda" />
    </jsp:include>

    <main>
        <!-- HERO SECTION -->
        <section id="home" class="relative mx-auto w-[90%] max-w-6xl pb-16 pt-6">
            <div class="grid items-center gap-10 md:grid-cols-2">
                <div>
                    <div class="mb-4 inline-flex items-center gap-2 rounded-full border border-red-100 bg-red-50 px-3.5 py-1.5 text-xs font-semibold text-red-600">
                        <i class="fa-solid fa-location-dot"></i>
                        <span>Tersedia di Surabaya &bull; 08.00 - 17.00 WIB</span>
                    </div>

                    <h1 class="text-4xl font-extrabold leading-tight tracking-tight text-slate-900 md:text-5xl">
                        Ideal Untuk
                        <br>
                        <span class="text-red-600">Mahasiswa.</span>
                    </h1>

                    <p class="mt-5 max-w-md text-sm leading-relaxed text-slate-500">
                        Temukan ketenangan dan kenyamanan belajar dengan fasilitas lengkap untuk dukung tugas kuliahmu.
                    </p>

                    <div class="mt-7 flex flex-wrap items-center gap-3">
                        <a
                            href="${ctx}/fasilitas"
                            class="inline-flex items-center justify-center gap-2.5 rounded-lg bg-red-600 px-6 py-3.5 text-sm font-semibold text-white shadow-lg shadow-red-600/20 transition hover:-translate-y-0.5 hover:bg-red-700"
                        >
                            <span>Cari Ruangan</span>
                            <i class="fa-solid fa-arrow-right text-xs"></i>
                        </a>

                        <a
                            href="#space"
                            class="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-200 bg-white px-5 py-3.5 text-sm font-semibold text-slate-700 shadow-xs transition hover:border-slate-300 hover:bg-slate-50"
                        >
                            <span>Lihat Tipe Ruang</span>
                        </a>
                    </div>
                </div>

                <div class="h-64 overflow-hidden rounded-2xl shadow-xl md:h-80">
                    <img
                        src="https://images.unsplash.com/photo-1527192491265-7e15c55b1ed2?auto=format&fit=crop&w=700&q=80"
                        alt="Suasana Urban Space"
                        class="h-full w-full object-cover"
                    >
                </div>
            </div>
        </section>

        <!-- FEATURES -->
        <section class="mx-auto w-[90%] max-w-6xl">
            <div class="mb-9 text-center">
                <h2 class="text-2xl font-bold">
                    Just Brilliant <span class="text-red-600">Workspace</span>
                </h2>
                <p class="mt-2 text-sm text-slate-500">
                    Dirancang khusus dengan standar kenyamanan dan fokus tertinggi untuk kebutuhan mahasiswa
                </p>
            </div>

            <div class="mb-16 grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-4">
                <div class="relative rounded-xl border border-slate-100 bg-white p-6 shadow-sm transition hover:-translate-y-1 hover:shadow-lg">
                    <span class="absolute right-4 top-4 rounded bg-slate-900 px-2 py-1 text-[9px] font-bold text-white">FAST</span>
                    <i class="fa-solid fa-wifi mb-4 text-2xl text-red-600"></i>
                    <h3 class="font-bold">High Speed Wi-Fi</h3>
                    <p class="mt-2 text-xs leading-relaxed text-slate-500">Koneksi internet stabil hingga 200 Mbps untuk zoom meeting, riset, dan upload tugas.</p>
                </div>
                <div class="relative rounded-xl border border-slate-100 bg-white p-6 shadow-sm transition hover:-translate-y-1 hover:shadow-lg">
                    <i class="fa-solid fa-mug-hot mb-4 text-2xl text-red-600"></i>
                    <h3 class="font-bold">Free Flow Drinks</h3>
                    <p class="mt-2 text-xs leading-relaxed text-slate-500">Nikmati air mineral, kopi, dan teh sepuasnya selama sesi belajar berlangsung.</p>
                </div>
                <div class="relative rounded-xl border border-slate-100 bg-white p-6 shadow-sm transition hover:-translate-y-1 hover:shadow-lg">
                    <i class="fa-solid fa-plug mb-4 text-2xl text-red-600"></i>
                    <h3 class="font-bold">Stop Kontak Personal</h3>
                    <p class="mt-2 text-xs leading-relaxed text-slate-500">Setiap meja dilengkapi colokan listrik pribadi agar laptop tetap menyala sepanjang hari.</p>
                </div>
                <div class="relative rounded-xl border border-slate-100 bg-white p-6 shadow-sm transition hover:-translate-y-1 hover:shadow-lg">
                    <span class="absolute right-4 top-4 rounded bg-slate-900 px-2 py-1 text-[9px] font-bold text-white">AC</span>
                    <i class="fa-solid fa-snowflake mb-4 text-2xl text-red-600"></i>
                    <h3 class="font-bold">Ruangan Nyaman</h3>
                    <p class="mt-2 text-xs leading-relaxed text-slate-500">Pilihan area Non-Smoking, Quiet Zone, dan Smoking Indoor yang sejuk dan tertata.</p>
                </div>
            </div>
        </section>

        <!-- AMBIENCE BANNER -->
        <section class="mx-auto mb-16 w-[90%] max-w-6xl overflow-hidden rounded-xl bg-slate-900 text-white shadow-xl">
            <img
                src="https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&w=1100&q=80"
                alt="Diskusi Belajar"
                class="h-64 w-full object-cover"
            >

            <div class="grid gap-6 p-7 md:grid-cols-3 md:items-center md:px-10">
                <div>
                    <h3 class="text-xl font-bold">
                        <i class="fa-solid fa-circle-check mr-2 text-red-500"></i>
                        Good Ambience
                    </h3>
                    <p class="mt-2 text-xs leading-relaxed text-slate-400">
                        Pencahayaan optimal dan suasana tenang untuk produktivitas maksimal.
                    </p>
                </div>

                <div class="border-t border-white/10 pt-5 md:border-l md:border-t-0 md:pl-8 md:pt-0">
                    <h3 class="text-3xl font-bold">100+</h3>
                    <p class="mt-1 text-xs text-slate-400">Kapasitas Kursi Belajar</p>
                </div>

                <div class="border-t border-white/10 pt-5 md:border-l md:border-t-0 md:pl-8 md:pt-0">
                    <h3 class="text-3xl font-bold">200+</h3>
                    <p class="mt-1 text-xs text-slate-400">Mahasiswa Setiap Hari</p>
                </div>
            </div>
        </section>

        <!-- BOOKING -->
        <section id="space" class="mx-auto w-[90%] max-w-6xl">
            <div class="mb-9 text-center">
                <h2 class="text-2xl font-bold">
                    <span class="text-red-600">Booking</span>
                </h2>
                <p class="mt-2 text-sm text-slate-500">
                    Pilih tipe area sesuai gaya belajar dan kebutuhan kelompokmu
                </p>
            </div>

            <div class="mb-16 grid gap-6 md:grid-cols-2">
                <div class="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm transition hover:shadow-lg sm:flex">
                    <img
                        src="https://images.unsplash.com/photo-1497366216548-37526070297c?auto=format&fit=crop&w=600&q=80"
                        alt="Individual Desk"
                        class="h-48 w-full object-cover sm:h-auto sm:w-2/5"
                    >
                    <div class="flex flex-1 flex-col justify-between p-5">
                        <div>
                            <h3 class="font-bold">Individual Desk</h3>
                            <p class="mt-2 text-xs leading-relaxed text-slate-500">
                                Meja fokus personal dengan stop kontak dan Wi-Fi cepat di Lantai 1 &amp; Lantai 2.
                            </p>
                        </div>
                        <div class="mt-5 flex items-center justify-between border-t border-slate-100 pt-4">
                            <span class="text-sm font-bold text-red-600">IDR 15.000 / Jam</span>
                            <a href="${ctx}/fasilitas" class="flex h-8 w-8 items-center justify-center rounded bg-red-600 text-white hover:bg-red-700">
                                <i class="fa-solid fa-arrow-right text-xs"></i>
                            </a>
                        </div>
                    </div>
                </div>

                <div class="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm transition hover:shadow-lg sm:flex">
                    <img
                        src="https://images.unsplash.com/photo-1517502884422-41eaead166d4?auto=format&fit=crop&w=600&q=80"
                        alt="Meeting Room"
                        class="h-48 w-full object-cover sm:h-auto sm:w-2/5"
                    >
                    <div class="flex flex-1 flex-col justify-between p-5">
                        <div>
                            <h3 class="font-bold">Meeting Room</h3>
                            <p class="mt-2 text-xs leading-relaxed text-slate-500">
                                Ruang diskusi kedap suara kapasitas 6–8 orang lengkap dengan Smart TV &amp; whiteboard.
                            </p>
                        </div>
                        <div class="mt-5 flex items-center justify-between border-t border-slate-100 pt-4">
                            <span class="text-sm font-bold text-red-600">IDR 40.000 / Jam</span>
                            <a href="${ctx}/fasilitas" class="flex h-8 w-8 items-center justify-center rounded bg-red-600 text-white hover:bg-red-700">
                                <i class="fa-solid fa-arrow-right text-xs"></i>
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <!-- URBANSPACE REWARDS -->
        <section id="poin" class="mx-auto mb-20 w-[90%] max-w-6xl">
            <div class="mb-8">
                <span class="inline-flex items-center gap-2 rounded-full bg-red-50 px-4 py-2 text-xs font-bold uppercase tracking-wider text-red-600">
                    <i class="fa-solid fa-gift"></i>
                    UrbanSpace Rewards
                </span>
                <h2 class="mt-5 text-3xl font-extrabold leading-tight md:text-4xl">
                    Urban Makin Hemat dengan <span class="text-red-600">Poin!</span>
                </h2>
                <p class="mt-3 max-w-2xl text-sm leading-relaxed text-slate-500">
                    Setiap reservasi memberikan keuntungan. Kumpulkan poin dan nikmati berbagai reward menarik dari UrbanSpace.
                </p>
            </div>

            <div class="grid grid-cols-1 items-stretch gap-6 lg:grid-cols-2">
                <div class="relative flex min-w-0 flex-col justify-between overflow-hidden rounded-2xl bg-slate-950 p-7 text-white shadow-xl md:p-9">
                    <div class="absolute -right-16 -top-20 h-64 w-64 rounded-full bg-red-600/20 blur-3xl"></div>
                    <div class="absolute -bottom-20 -left-10 h-52 w-52 rounded-full bg-amber-400/10 blur-3xl"></div>

                    <div class="relative">
                        <div class="flex items-center justify-between gap-4">
                            <div>
                                <p class="text-xs font-semibold uppercase tracking-[3px] text-slate-400">Membership Program</p>
                                <h3 class="mt-2 text-xl font-extrabold md:text-2xl">
                                    URBANSPACE <span class="text-red-500">REWARDS</span>
                                </h3>
                            </div>
                            <div class="flex h-14 w-14 shrink-0 items-center justify-center rounded-2xl border border-amber-400/30 bg-amber-400/10 text-amber-400">
                                <i class="fa-solid fa-crown text-2xl"></i>
                            </div>
                        </div>

                        <div class="mt-12">
                            <p class="text-xs font-semibold uppercase tracking-widest text-slate-400">Your Reward Benefits</p>
                            <h2 class="mt-4 text-3xl font-extrabold leading-tight md:text-4xl">
                                More Points, <span class="text-amber-400">More Savings.</span>
                            </h2>
                            <p class="mt-4 max-w-md text-sm leading-relaxed text-slate-400">
                                Nikmati keuntungan eksklusif dari setiap transaksi reservasi dan kumpulkan poin untuk pengalaman booking berikutnya.
                            </p>
                        </div>
                    </div>

                    <div class="relative mt-10 grid grid-cols-2 gap-4 border-t border-white/10 pt-6">
                        <div class="min-w-0">
                            <div class="flex items-center gap-2 text-amber-400">
                                <i class="fa-solid fa-coins"></i>
                                <span class="text-xs font-bold">POINT REWARD</span>
                            </div>
                            <p class="mt-3 text-xl font-extrabold">10% Cashback</p>
                            <p class="mt-2 text-xs text-slate-400">Setiap transaksi reservasi</p>
                        </div>
                        <div class="min-w-0 border-l border-white/10 pl-5">
                            <div class="flex items-center gap-2 text-amber-400">
                                <i class="fa-solid fa-gift"></i>
                                <span class="text-xs font-bold">REDEMPTION</span>
                            </div>
                            <p class="mt-3 text-xl font-extrabold">Point Exchange</p>
                            <p class="mt-2 text-xs text-slate-400">Tukarkan poinmu</p>
                        </div>
                    </div>
                </div>

                <div class="flex min-w-0 flex-col gap-6">
                    <div class="flex-1 rounded-2xl border border-slate-200 border-l-4 border-l-red-600 bg-white p-7 shadow-sm transition duration-300 hover:-translate-y-1 hover:shadow-lg">
                        <div class="flex items-center justify-between">
                            <span class="text-xs font-extrabold uppercase tracking-wider text-slate-400">Level 1 - Cashback</span>
                            <div class="flex h-12 w-12 items-center justify-center rounded-xl bg-red-50 text-red-600">
                                <i class="fa-solid fa-coins text-xl"></i>
                            </div>
                        </div>
                        <h3 class="mt-5 text-xl font-extrabold text-slate-900">Kumpulkan Poin</h3>
                        <p class="mt-3 text-sm leading-relaxed text-slate-500">
                            Dapatkan cashback poin sebesar 10% secara instan dari setiap transaksi reservasi meja dan ruang kerja.
                        </p>
                        <div class="mt-5 rounded-lg bg-red-50 p-4">
                            <p class="text-sm font-semibold text-red-600">
                                <i class="fa-solid fa-circle-check mr-2"></i>
                                Setiap transaksi memberikan reward!
                            </p>
                        </div>
                    </div>

                    <div class="flex-1 rounded-2xl border border-slate-200 border-l-4 border-l-amber-500 bg-white p-7 shadow-sm transition duration-300 hover:-translate-y-1 hover:shadow-lg">
                        <div class="flex items-center justify-between">
                            <span class="text-xs font-extrabold uppercase tracking-wider text-slate-400">Rewards - Redeem</span>
                            <div class="flex h-12 w-12 items-center justify-center rounded-xl bg-amber-50 text-amber-500">
                                <i class="fa-solid fa-gift text-xl"></i>
                            </div>
                        </div>
                        <h3 class="mt-5 text-xl font-extrabold text-slate-900">Tukar Poin</h3>
                        <p class="mt-3 text-sm leading-relaxed text-slate-500">
                            Gunakan poin yang telah terkumpul untuk mendapatkan potongan harga reservasi berikutnya.
                        </p>
                        <a href="${ctx}/fasilitas"
                           class="mt-5 flex items-center justify-between rounded-lg bg-amber-50 p-4 text-sm font-bold text-amber-600 transition hover:bg-amber-100">
                            Mulai Kumpulkan Reward
                            <i class="fa-solid fa-arrow-right"></i>
                        </a>
                    </div>
                </div>
            </div>
        </section>

        <!-- HAPPY HOUR -->
        <section class="mx-auto mb-16 flex w-[90%] max-w-6xl flex-col justify-between gap-5 rounded-xl bg-slate-900 p-7 text-white shadow-xl sm:flex-row sm:items-center sm:px-10">
            <div>
                <h3 class="font-extrabold tracking-wider">
                    SPECIAL HAPPY HOUR
                    <span class="ml-2 rounded bg-red-600 px-2 py-1 text-[10px]">HEMAT 40%</span>
                </h3>
                <p class="mt-2 text-xs text-slate-400">Senin - Kamis | 08.00 - 12.00 WIB</p>
            </div>
            <div class="sm:text-right">
                <p class="text-xs text-slate-400">Mulai dari</p>
                <h3 class="text-xl font-bold text-red-400">IDR 10.000 / 2 Jam</h3>
            </div>
        </section>

        <!-- FAQ -->
        <section id="faq" class="mx-auto w-[90%] max-w-6xl">
            <div class="mb-9 text-center">
                <h2 class="text-2xl font-bold">
                    Frequently <span class="text-red-600">Asked Question</span>
                </h2>
            </div>

            <div class="mb-16 grid gap-4 md:grid-cols-2">
                <div class="faq-item overflow-hidden rounded-lg border border-slate-200 bg-white">
                    <button type="button" class="faq-question flex w-full items-center justify-between p-4 text-left text-sm font-medium">
                        Jam berapa Urban Space buka?
                        <span class="faq-icon text-lg font-bold text-red-600">+</span>
                    </button>
                    <div class="faq-answer hidden border-t border-slate-100 px-4 py-4 text-xs leading-relaxed text-slate-500">
                        Urban Space buka setiap hari pukul 08.00 - 17.00 WIB.
                    </div>
                </div>
                <div class="faq-item overflow-hidden rounded-lg border border-slate-200 bg-white">
                    <button type="button" class="faq-question flex w-full items-center justify-between p-4 text-left text-sm font-medium">
                        Apakah bisa pilih nomor meja sendiri?
                        <span class="faq-icon text-lg font-bold text-red-600">+</span>
                    </button>
                    <div class="faq-answer hidden border-t border-slate-100 px-4 py-4 text-xs leading-relaxed text-slate-500">
                        Bisa! Kamu dapat memilih langsung meja atau Meeting Room yang tersedia melalui denah interaktif di halaman Our Space.
                    </div>
                </div>
                <div class="faq-item overflow-hidden rounded-lg border border-slate-200 bg-white">
                    <button type="button" class="faq-question flex w-full items-center justify-between p-4 text-left text-sm font-medium">
                        Bagaimana cara mendapatkan dan menukar poin?
                        <span class="faq-icon text-lg font-bold text-red-600">+</span>
                    </button>
                    <div class="faq-answer hidden border-t border-slate-100 px-4 py-4 text-xs leading-relaxed text-slate-500">
                        Setiap transaksi terverifikasi memberikan cashback 10% dalam bentuk poin (1 poin = Rp50) yang bisa langsung dipakai di reservasi berikutnya.
                    </div>
                </div>
                <div class="faq-item overflow-hidden rounded-lg border border-slate-200 bg-white">
                    <button type="button" class="faq-question flex w-full items-center justify-between p-4 text-left text-sm font-medium">
                        Metode pembayaran apa saja yang didukung?
                        <span class="faq-icon text-lg font-bold text-red-600">+</span>
                    </button>
                    <div class="faq-answer hidden border-t border-slate-100 px-4 py-4 text-xs leading-relaxed text-slate-500">
                        Kami menerima pembayaran Cash di lokasi maupun Non-Cash (QRIS, transfer bank, dan e-wallet).
                    </div>
                </div>
            </div>
        </section>

        <!-- LOCATION -->
        <section id="lokasi" class="mx-auto mb-16 grid w-[90%] max-w-6xl overflow-hidden rounded-xl border border-slate-200 bg-white md:grid-cols-2">
            <div class="flex flex-col justify-between p-7 md:p-10">
                <div>
                    <h2 class="text-2xl font-extrabold">
                        Come On! <span class="text-red-600">Work In Here!</span>
                    </h2>
                    <p class="mt-3 text-xs leading-relaxed text-slate-500">
                        Kunjungi cabang terdekat dan rasakan suasana belajar yang tenang, nyaman, dan produktif.
                    </p>
                    <div class="mt-6 h-36 overflow-hidden rounded-lg border border-slate-200">
                        <iframe
                            src="https://www.google.com/maps?q=Surabaya,East%20Java&output=embed"
                            class="h-full w-full border-0"
                            loading="lazy"
                            title="Lokasi Urban Space Surabaya">
                        </iframe>
                    </div>
                </div>

                <div class="mt-6 flex items-center justify-between border-t border-slate-100 pt-5">
                    <div>
                        <h3 class="text-sm font-bold">Surabaya Center</h3>
                        <p class="mt-1 text-xs text-slate-500">Buka 08.00 - 17.00 WIB</p>
                    </div>
                    <a
                        href="https://www.google.com/maps/place/Urban+Space+Surabaya/@-7.3292113,112.6758089,13z"
                        target="_blank"
                        rel="noopener noreferrer"
                        class="rounded-md bg-red-600 px-4 py-2.5 text-xs font-semibold text-white transition hover:bg-red-700">
                        Buka Rute
                    </a>
                </div>
            </div>

            <div class="min-h-64">
                <img
                    src="https://images.unsplash.com/photo-1527192491265-7e15c55b1ed2?auto=format&fit=crop&w=600&q=80"
                    alt="Interior Urban Space"
                    class="h-full w-full object-cover"
                >
            </div>
        </section>
    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />
    <script src="${ctx}/assets/js/beranda.js"></script>
</body>
</html>
