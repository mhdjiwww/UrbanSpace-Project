<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="id">
<head>
    <jsp:include page="/WEB-INF/views/layouts/head.jsp">
        <jsp:param name="title" value="Riwayat Booking - Urban Space" />
    </jsp:include>
</head>
<body class="min-h-screen bg-slate-50 font-['Poppins'] text-slate-800">
    <jsp:include page="/WEB-INF/views/partials/navbar.jsp">
        <jsp:param name="active" value="riwayat" />
        <jsp:param name="sticky" value="true" />
    </jsp:include>

    <main class="mx-auto w-[90%] max-w-6xl space-y-6 py-8">
        <!-- Header -->
        <section class="flex flex-col justify-between gap-4 md:flex-row md:items-end">
            <div>
                <p class="text-xs font-bold uppercase tracking-[2px] text-red-600">Urban Space Member</p>
                <h1 class="mt-1 text-2xl font-extrabold text-slate-900 md:text-3xl">
                    Riwayat <span class="text-red-600">Booking Saya</span>
                </h1>
                <p class="mt-1 text-xs text-slate-500">
                    Pantau seluruh sesi reservasi yang aktif, menunggu pembayaran, selesai, maupun dibatalkan.
                </p>
            </div>

            <div class="flex flex-wrap gap-2">
                <a href="${ctx}/konfirmasi" class="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 bg-white px-4 py-2.5 text-xs font-semibold text-slate-700 shadow-xs transition hover:border-red-300 hover:text-red-600">
                    <i class="fa-solid fa-file-invoice"></i>
                    <span>Konfirmasi &amp; Invoice</span>
                </a>
                <a href="${ctx}/fasilitas" class="inline-flex items-center gap-1.5 rounded-lg bg-red-600 px-4 py-2.5 text-xs font-semibold text-white shadow-sm transition hover:bg-red-700">
                    <i class="fa-solid fa-plus"></i>
                    <span>Pesan Ruang Baru</span>
                </a>
            </div>
        </section>

        <!-- Statistik Ringkas -->
        <section class="grid grid-cols-1 gap-4 sm:grid-cols-3">
            <div class="rounded-xl border border-slate-200 bg-white p-5 shadow-xs">
                <div class="text-xs font-medium text-slate-400">Total Booking</div>
                <div class="mt-1 text-2xl font-extrabold text-slate-900">${empty totalBookings ? 0 : totalBookings} Sesi</div>
            </div>
            <div class="rounded-xl border border-slate-200 bg-white p-5 shadow-xs">
                <div class="text-xs font-medium text-slate-400">Total Jam Nugas (Terverifikasi)</div>
                <div class="mt-1 text-2xl font-extrabold text-slate-900">${empty verifiedHours ? 0 : verifiedHours} Jam</div>
            </div>
            <div class="rounded-xl border border-slate-200 bg-white p-5 shadow-xs">
                <div class="text-xs font-medium text-slate-400">Saldo Poin Aktif</div>
                <div class="mt-1 text-2xl font-extrabold text-emerald-600">
                    <fmt:formatNumber value="${empty userPoints ? 0 : userPoints}" pattern="#,##0" /> Poin
                </div>
            </div>
        </section>

        <!-- Filter & Pencarian -->
        <c:set var="currentStatus" value="${empty status ? 'all' : status}" />
        <section class="rounded-xl border border-slate-200 bg-white p-5 shadow-xs">
            <form method="GET" action="${ctx}/riwayat-booking" class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                <div class="flex flex-wrap gap-1.5 text-xs font-semibold">
                    <a href="${ctx}/riwayat-booking" class="rounded-lg px-3.5 py-2 transition ${currentStatus eq 'all' ? 'bg-slate-900 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'}">Semua</a>
                    <a href="${ctx}/riwayat-booking?status=active" class="rounded-lg px-3.5 py-2 transition ${currentStatus eq 'active' ? 'bg-slate-900 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'}">Aktif</a>
                    <a href="${ctx}/riwayat-booking?status=pending" class="rounded-lg px-3.5 py-2 transition ${currentStatus eq 'pending' ? 'bg-slate-900 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'}">Menunggu Bayar</a>
                    <a href="${ctx}/riwayat-booking?status=completed" class="rounded-lg px-3.5 py-2 transition ${currentStatus eq 'completed' ? 'bg-slate-900 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'}">Selesai</a>
                    <a href="${ctx}/riwayat-booking?status=cancelled" class="rounded-lg px-3.5 py-2 transition ${currentStatus eq 'cancelled' ? 'bg-slate-900 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'}">Dibatalkan</a>
                </div>

                <div class="flex items-center gap-2">
                    <c:if test="${currentStatus ne 'all'}">
                        <input type="hidden" name="status" value="<c:out value='${currentStatus}' />">
                    </c:if>
                    <div class="flex flex-1 items-center rounded-lg border border-slate-300 bg-slate-50 px-3 py-2 focus-within:border-red-500 focus-within:bg-white sm:w-60">
                        <i class="fa-solid fa-magnifying-glass mr-2 text-xs text-slate-400"></i>
                        <input type="search" name="search" value="<c:out value='${search}' />" placeholder="Cari kode booking / meja..." class="w-full bg-transparent text-xs text-slate-800 outline-none">
                    </div>
                    <button type="submit" class="rounded-lg bg-red-600 px-4 py-2 text-xs font-semibold text-white transition hover:bg-red-700">Cari</button>
                </div>
            </form>
        </section>

        <!-- Daftar Booking -->
        <section class="space-y-3">
            <c:choose>
                <c:when test="${not empty bookings}">
                    <c:forEach var="item" items="${bookings}">
                        <c:choose>
                            <c:when test="${item.status eq 'cancelled'}">
                                <c:set var="badgeLabel" value="DIBATALKAN" />
                                <c:set var="badgeClass" value="border-red-200 bg-red-50 text-red-700" />
                            </c:when>
                            <c:when test="${item.status eq 'verified'}">
                                <c:set var="badgeLabel" value="LUNAS / AKTIF" />
                                <c:set var="badgeClass" value="border-emerald-200 bg-emerald-50 text-emerald-700" />
                            </c:when>
                            <c:when test="${item.status eq 'waiting_verification'}">
                                <c:set var="badgeLabel" value="MENUNGGU VERIFIKASI" />
                                <c:set var="badgeClass" value="border-blue-200 bg-blue-50 text-blue-700" />
                            </c:when>
                            <c:otherwise>
                                <c:set var="badgeLabel" value="MENUNGGU PEMBAYARAN" />
                                <c:set var="badgeClass" value="border-amber-200 bg-amber-50 text-amber-700" />
                            </c:otherwise>
                        </c:choose>

                        <div class="flex flex-col justify-between gap-4 rounded-xl border border-slate-200 bg-white p-5 shadow-xs transition hover:border-red-400 md:flex-row md:items-center">
                            <div class="space-y-1.5">
                                <div class="flex flex-wrap items-center gap-2">
                                    <span class="font-mono text-xs font-bold text-slate-500"><c:out value="${item.bookingCode}" /></span>
                                    <span class="rounded-full border px-2.5 py-0.5 text-[10px] font-bold uppercase tracking-wider ${badgeClass}">${badgeLabel}</span>
                                </div>
                                <div class="text-base font-extrabold text-slate-900">
                                    <c:out value="${empty item.space ? 'Ruangan' : item.space.name}" />
                                    <c:if test="${not empty item.space and not empty item.space.code}">
                                        (<c:out value="${item.space.code}" />)
                                    </c:if>
                                    <span class="text-xs font-semibold text-slate-400">&bull; <c:out value="${empty item.space ? '-' : item.space.category}" /></span>
                                </div>
                                <div class="text-xs text-slate-600">
                                    ${item.bookingDate} &bull; ${item.startTime} - ${item.endTime} WIB (${item.duration} Jam)
                                </div>
                                <div class="text-[11px] text-slate-400">
                                    <c:out value="${empty item.space ? '-' : item.space.floor}" /> &bull; <c:out value="${empty item.paymentProvider ? item.paymentMethod : item.paymentProvider}" />
                                </div>
                            </div>

                            <div class="flex flex-row items-center justify-between gap-3 border-t border-slate-100 pt-3 md:flex-col md:items-end md:border-t-0 md:pt-0">
                                <div class="text-left md:text-right">
                                    <div class="text-[11px] font-medium text-slate-400">Total Biaya</div>
                                    <div class="text-lg font-extrabold text-red-600">
                                        IDR <fmt:formatNumber value="${item.totalPrice}" pattern="#,##0" />
                                    </div>
                                    <c:if test="${item.pointsEarned gt 0 and item.status eq 'verified'}">
                                        <div class="text-[10px] font-bold text-emerald-600">+<fmt:formatNumber value="${item.pointsEarned}" pattern="#,##0" /> Poin</div>
                                    </c:if>
                                </div>
                                <div class="flex items-center gap-2">
                                    <a href="${ctx}/konfirmasi?code=${item.bookingCode}" class="rounded-lg bg-slate-900 px-3.5 py-2 text-xs font-semibold text-white transition hover:bg-slate-800">
                                        Lihat Invoice
                                    </a>
                                    <a href="${ctx}/fasilitas" class="rounded-lg bg-red-50 px-3 py-2 text-xs font-semibold text-red-600 transition hover:bg-red-100">
                                        Pesan Lagi
                                    </a>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <div class="rounded-xl border border-slate-200 bg-white p-10 text-center">
                        <i class="fa-regular fa-calendar-xmark mb-2 text-3xl text-slate-300"></i>
                        <p class="text-sm font-bold text-slate-700">Belum Ada Riwayat Booking</p>
                        <p class="mt-1 text-xs text-slate-400">Mulai pilih meja atau Meeting Room di halaman denah fasilitas.</p>
                        <a href="${ctx}/fasilitas" class="mt-4 inline-flex items-center gap-2 rounded-lg bg-red-600 px-4 py-2 text-xs font-semibold text-white hover:bg-red-700">
                            <i class="fa-regular fa-map"></i>
                            <span>Lihat Denah Ruang</span>
                        </a>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp">
        <jsp:param name="marginTop" value="mt-16" />
    </jsp:include>
</body>
</html>
