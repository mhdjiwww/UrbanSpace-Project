<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="isSticky" value="${param.sticky eq 'true'}" />
<c:set var="activeNav" value="${param.active}" />
<c:set var="navUser" value="${sessionScope.user}" />

<header class="${isSticky ? 'no-print sticky top-0 z-30 border-b border-slate-100 bg-white' : 'no-print mx-auto w-[90%] max-w-6xl'}">
    <div class="${isSticky ? 'mx-auto w-[90%] max-w-6xl' : ''}">
        <nav class="flex items-center justify-between ${isSticky ? 'py-5' : 'py-6'}">

            <%-- LOGO --%>
            <a href="${ctx}/beranda" class="flex items-center">
                <img
                    src="${ctx}/assets/images/logo-urbanspace.png"
                    alt="Urban Space"
                    class="h-8 w-auto object-contain"
                >
            </a>

            <%-- MENU UTAMA --%>
            <ul class="hidden items-center gap-8 text-sm font-medium text-slate-500 md:flex">
                <li>
                    <a href="${ctx}/beranda"
                       class="${activeNav eq 'beranda' ? 'font-semibold text-red-600' : 'transition hover:text-red-600'}">
                        Home
                    </a>
                </li>
                <li>
                    <a href="${ctx}/fasilitas"
                       class="${activeNav eq 'fasilitas' ? 'font-semibold text-red-600' : 'transition hover:text-red-600'}">
                        Our Space
                    </a>
                </li>
                <li>
                    <a href="${ctx}/beranda#poin"
                       class="transition hover:text-red-600">
                        Tukar Poin
                    </a>
                </li>
                <li>
                    <a href="${ctx}/beranda#faq"
                       class="transition hover:text-red-600">
                        FAQ
                    </a>
                </li>
            </ul>

            <%-- LOGIN / PROFIL PENGGUNA & HAMBURGER MOBILE --%>
            <div class="relative flex items-center gap-2.5">
                <c:choose>
                    <c:when test="${empty navUser}">
                        <a
                            href="${ctx}/login"
                            class="rounded-md bg-red-600 px-4 py-2 text-xs font-semibold text-white shadow-lg shadow-red-200 transition hover:bg-red-700 sm:px-5 sm:py-2.5 sm:text-sm"
                        >
                            <i class="fa-solid fa-arrow-right-to-bracket mr-1.5 sm:mr-2"></i>
                            Join Us
                        </a>
                    </c:when>
                    <c:otherwise>
                        <c:set var="navWords" value="${fn:split(fn:trim(navUser.name), ' ')}" />
                        <c:choose>
                            <c:when test="${fn:length(navWords) gt 1}">
                                <c:set var="navInitials" value="${fn:toUpperCase(fn:substring(navWords[0], 0, 1))}${fn:toUpperCase(fn:substring(navWords[1], 0, 1))}" />
                            </c:when>
                            <c:otherwise>
                                <c:set var="navInitials" value="${fn:toUpperCase(fn:substring(navUser.name, 0, 2))}" />
                            </c:otherwise>
                        </c:choose>

                        <div class="relative" id="navUserProfile">
                            <button
                                type="button"
                                id="navProfileToggle"
                                class="flex items-center gap-3 border-l border-slate-200 pl-3 text-left transition hover:opacity-85 sm:pl-4"
                            >
                                <div class="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-slate-900 text-xs font-bold uppercase text-white">
                                    <c:out value="${navInitials}" />
                                </div>
                                <div class="hidden text-left sm:block">
                                    <p class="max-w-[200px] truncate text-xs font-bold text-slate-800"><c:out value="${navUser.email}" /></p>
                                    <p class="text-[10px] font-semibold text-red-600">
                                        ${navUser.staff ? 'Administrator' : 'Customer'}
                                    </p>
                                </div>
                            </button>

                            <div
                                id="navProfileDropdown"
                                class="absolute right-0 top-full z-50 mt-3 hidden w-56 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xl"
                            >
                                <div class="border-b border-slate-100 bg-slate-50 px-4 py-3">
                                    <p class="truncate text-xs font-bold text-slate-900"><c:out value="${navUser.name}" /></p>
                                    <p class="truncate text-[11px] text-slate-500"><c:out value="${navUser.email}" /></p>
                                </div>

                                <div class="p-1.5 text-xs font-medium text-slate-600">
                                    <c:choose>
                                        <c:when test="${navUser.staff}">
                                            <a href="${ctx}/admin/dashboard" class="flex items-center gap-2.5 rounded-lg px-3 py-2 text-red-600 transition hover:bg-red-50">
                                                <i class="fa-solid fa-gauge-high w-4 text-center"></i>
                                                <span>Dashboard Admin</span>
                                            </a>
                                        </c:when>
                                        <c:otherwise>
                                            <a href="${ctx}/konfirmasi" class="flex items-center gap-2.5 rounded-lg px-3 py-2 transition hover:bg-slate-100 hover:text-slate-900">
                                                <i class="fa-solid fa-file-invoice w-4 text-center text-slate-400"></i>
                                                <span>Invoice &amp; Riwayat</span>
                                            </a>
                                            <a href="${ctx}/reservasi" class="flex items-center gap-2.5 rounded-lg px-3 py-2 transition hover:bg-slate-100 hover:text-slate-900">
                                                <i class="fa-regular fa-calendar-check w-4 text-center text-slate-400"></i>
                                                <span>Reservasi Meja</span>
                                            </a>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <div class="border-t border-slate-100 p-1.5">
                                    <form action="${ctx}/logout" method="POST">
                                        <button
                                            type="submit"
                                            class="flex w-full items-center gap-2.5 rounded-lg px-3 py-2 text-left text-xs font-semibold text-red-600 transition hover:bg-red-50"
                                        >
                                            <i class="fa-solid fa-arrow-right-from-bracket w-4 text-center"></i>
                                            <span>Logout</span>
                                        </button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>

                <button
                    type="button"
                    id="mobileMenuToggle"
                    aria-expanded="false"
                    aria-controls="mobileNavMenu"
                    aria-label="Buka menu navigasi"
                    class="inline-flex h-9 w-9 items-center justify-center rounded-lg border border-slate-200 bg-white text-slate-700 transition hover:border-red-300 hover:bg-red-50 hover:text-red-600 md:hidden"
                >
                    <i id="mobileMenuIcon" class="fa-solid fa-bars text-base"></i>
                </button>
            </div>

        </nav>

        <%-- MENU NAVIGASI MOBILE --%>
        <div id="mobileNavMenu" class="hidden border-t border-slate-100 bg-white pb-4 pt-3 md:hidden">
            <ul class="space-y-1 text-sm font-medium text-slate-600">
                <li>
                    <a href="${ctx}/beranda"
                       class="block rounded-lg px-3 py-2.5 ${activeNav eq 'beranda' ? 'bg-red-50 font-semibold text-red-600' : 'transition hover:bg-slate-50 hover:text-red-600'}">
                        Home
                    </a>
                </li>
                <li>
                    <a href="${ctx}/fasilitas"
                       class="block rounded-lg px-3 py-2.5 ${activeNav eq 'fasilitas' ? 'bg-red-50 font-semibold text-red-600' : 'transition hover:bg-slate-50 hover:text-red-600'}">
                        Our Space
                    </a>
                </li>
                <li>
                    <a href="${ctx}/beranda#poin"
                       class="block rounded-lg px-3 py-2.5 transition hover:bg-slate-50 hover:text-red-600">
                        Tukar Poin
                    </a>
                </li>
                <li>
                    <a href="${ctx}/beranda#faq"
                       class="block rounded-lg px-3 py-2.5 transition hover:bg-slate-50 hover:text-red-600">
                        FAQ
                    </a>
                </li>
                <c:if test="${not empty navUser}">
                    <li class="my-2 border-t border-slate-100 pt-2">
                        <c:choose>
                            <c:when test="${navUser.staff}">
                                <a href="${ctx}/admin/dashboard"
                                   class="block rounded-lg px-3 py-2.5 font-semibold text-red-600 transition hover:bg-red-50">
                                    <i class="fa-solid fa-gauge-high mr-2"></i>Dashboard Admin
                                </a>
                            </c:when>
                            <c:otherwise>
                                <a href="${ctx}/reservasi"
                                   class="block rounded-lg px-3 py-2.5 ${activeNav eq 'reservasi' ? 'bg-red-50 font-semibold text-red-600' : 'transition hover:bg-slate-50 hover:text-red-600'}">
                                    <i class="fa-regular fa-calendar-check mr-2 text-slate-400"></i>Reservasi Meja
                                </a>
                                <a href="${ctx}/konfirmasi"
                                   class="block rounded-lg px-3 py-2.5 ${activeNav eq 'konfirmasi' ? 'bg-red-50 font-semibold text-red-600' : 'transition hover:bg-slate-50 hover:text-red-600'}">
                                    <i class="fa-solid fa-file-invoice mr-2 text-slate-400"></i>Invoice &amp; Riwayat
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </li>
                </c:if>
            </ul>
        </div>
    </div>
</header>

<script src="${ctx}/assets/js/navbar-auth.js" defer></script>
