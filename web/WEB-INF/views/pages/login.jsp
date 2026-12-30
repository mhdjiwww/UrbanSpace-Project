<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="id">
<head>
    <jsp:include page="/WEB-INF/views/layouts/head.jsp">
        <jsp:param name="title" value="Login - Urban Space" />
    </jsp:include>
</head>
<body class="min-h-screen flex items-center justify-center relative overflow-x-hidden bg-slate-900 font-['Poppins']">
    <!-- Background Image -->
    <img
        src="https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&w=1600&q=85"
        alt="Suasana belajar mahasiswa"
        class="fixed inset-0 h-full w-full object-cover"
    >
    <div class="fixed inset-0 bg-black/30 backdrop-blur-[1px]"></div>

    <!-- Back to Home -->
    <a
        href="${ctx}/beranda"
        class="fixed left-6 top-6 z-20 inline-flex items-center gap-2 rounded-full border border-white/60 bg-white/90 px-4 py-2 text-sm font-semibold text-slate-800 shadow-lg transition hover:-translate-y-0.5 hover:bg-white hover:text-red-600"
    >
        <i class="fa-solid fa-arrow-left"></i>
        <span>Ke Beranda</span>
    </a>

    <!-- Login Wrapper -->
    <main class="relative z-10 mx-4 my-20 w-full max-w-sm">
        <div class="overflow-hidden rounded-2xl border border-white/80 bg-white shadow-2xl">

            <!-- Customer / Staff Tabs -->
            <div class="flex border-b border-slate-200 bg-slate-50">
                <button
                    type="button"
                    id="tabCustomer"
                    class="tab-btn flex-1 border-b-[3px] border-red-600 bg-white py-3 text-sm font-semibold text-slate-900"
                >
                    Customer
                </button>
                <button
                    type="button"
                    id="tabStaff"
                    class="tab-btn flex-1 border-b-[3px] border-transparent py-3 text-sm font-semibold text-slate-500 transition hover:text-slate-800"
                >
                    Staff
                </button>
            </div>

            <!-- Card Body -->
            <div class="px-7 pb-8 pt-7">
                <div class="mb-7 text-center">
                    <div class="mb-3 flex justify-center">
                        <img
                            src="${ctx}/assets/images/logo-urbanspace.png"
                            alt="Urban Space"
                            class="h-8 w-auto object-contain"
                        >
                    </div>
                    <h1 id="loginTitle" class="text-lg font-bold text-slate-800">Login to your account</h1>
                    <p id="loginSubtitle" class="mt-1 text-xs text-slate-400">Enter your credentials below</p>
                </div>

                <!-- LOGIN FORM -->
                <form
                    id="loginForm"
                    action="${ctx}/login"
                    method="POST"
                    class="${param.form_type eq 'register' or requestScope.formType eq 'register' ? 'hidden' : ''}"
                >
                    <input type="hidden" name="role" id="loginRole" value="${empty requestScope.oldRole ? 'customer' : requestScope.oldRole}">
                    <input type="hidden" name="form_type" value="login">

                    <c:if test="${not empty requestScope.success}">
                        <div class="mb-4 rounded-lg bg-green-50 p-3 text-xs text-green-700">
                            <c:out value="${requestScope.success}" />
                        </div>
                    </c:if>

                    <c:if test="${not empty requestScope.error}">
                        <div class="mb-4 rounded-lg bg-red-50 p-3 text-xs text-red-600">
                            <c:out value="${requestScope.error}" />
                        </div>
                    </c:if>

                    <div class="mb-5">
                        <label for="emailInput" class="mb-2 block text-xs font-semibold text-slate-600">Email</label>
                        <div class="flex items-center rounded-lg border border-slate-300 transition focus-within:border-red-500 focus-within:ring-2 focus-within:ring-red-100">
                            <i class="fa-regular fa-envelope ml-3 text-sm text-slate-400"></i>
                            <input
                                type="email"
                                id="emailInput"
                                name="email"
                                value="<c:out value='${requestScope.oldEmail}' />"
                                placeholder="john@doe.com"
                                required
                                autocomplete="email"
                                class="w-full rounded-lg bg-transparent px-3 py-3 text-sm text-slate-800 outline-none placeholder:text-slate-400"
                            >
                        </div>
                    </div>

                    <div class="mb-4">
                        <label for="passwordInput" class="mb-2 block text-xs font-semibold text-slate-600">Password</label>
                        <div class="flex items-center rounded-lg border border-slate-300 transition focus-within:border-red-500 focus-within:ring-2 focus-within:ring-red-100">
                            <i class="fa-solid fa-lock ml-3 text-sm text-slate-400"></i>
                            <input
                                type="password"
                                id="passwordInput"
                                name="password"
                                placeholder="Masukkan password"
                                required
                                autocomplete="current-password"
                                class="w-full rounded-lg bg-transparent px-3 py-3 text-sm text-slate-800 outline-none placeholder:text-slate-400"
                            >
                            <button type="button" id="togglePasswordBtn" class="px-3 text-slate-400 transition hover:text-slate-700" title="Lihat atau sembunyikan password">
                                <i class="fa-regular fa-eye" id="eyeIcon"></i>
                            </button>
                        </div>
                    </div>

                    <div class="mb-6 flex items-center justify-between text-xs">
                        <label class="flex cursor-pointer items-center gap-2 text-slate-600">
                            <input type="checkbox" id="rememberMe" name="remember" value="1" class="accent-red-600">
                            Remember me
                        </label>
                        <a href="#" id="forgotPassword" class="font-medium text-red-600 transition hover:text-red-700 hover:underline">
                            Forgot password?
                        </a>
                    </div>

                    <button
                        type="submit"
                        id="submitBtn"
                        class="w-full rounded-lg bg-red-600 py-3 text-sm font-semibold text-white shadow-md shadow-red-600/20 transition hover:bg-red-700 active:scale-[0.99]"
                    >
                        Login
                    </button>

                    <div class="my-5 flex items-center gap-3">
                        <div class="h-px flex-1 bg-slate-200"></div>
                        <span class="whitespace-nowrap text-xs text-slate-400">Don't have an account?</span>
                        <div class="h-px flex-1 bg-slate-200"></div>
                    </div>

                    <button
                        type="button"
                        id="signUp"
                        class="block w-full rounded-lg border border-slate-300 py-2.5 text-center text-sm font-semibold text-slate-700 transition hover:border-slate-400 hover:bg-slate-50"
                    >
                        Sign up
                    </button>
                </form>

                <!-- REGISTER FORM -->
                <form
                    id="registerForm"
                    action="${ctx}/register"
                    method="POST"
                    class="${param.form_type eq 'register' or requestScope.formType eq 'register' ? '' : 'hidden'}"
                >
                    <input type="hidden" name="form_type" value="register">

                    <div class="mb-5">
                        <label for="registerName" class="mb-2 block text-xs font-semibold text-slate-600">Full Name</label>
                        <div class="flex items-center rounded-lg border border-slate-300 transition focus-within:border-red-500 focus-within:ring-2 focus-within:ring-red-100">
                            <i class="fa-regular fa-user ml-3 text-sm text-slate-400"></i>
                            <input
                                type="text"
                                id="registerName"
                                name="name"
                                value="<c:out value='${requestScope.oldName}' />"
                                placeholder="Masukkan nama lengkap"
                                required
                                autocomplete="name"
                                class="w-full rounded-lg bg-transparent px-3 py-3 text-sm text-slate-800 outline-none placeholder:text-slate-400"
                            >
                        </div>
                    </div>

                    <div class="mb-5">
                        <label for="registerEmail" class="mb-2 block text-xs font-semibold text-slate-600">Email</label>
                        <div class="flex items-center rounded-lg border border-slate-300 transition focus-within:border-red-500 focus-within:ring-2 focus-within:ring-red-100">
                            <i class="fa-regular fa-envelope ml-3 text-sm text-slate-400"></i>
                            <input
                                type="email"
                                id="registerEmail"
                                name="email"
                                value="<c:out value='${requestScope.oldEmail}' />"
                                placeholder="john@doe.com"
                                required
                                autocomplete="email"
                                class="w-full rounded-lg bg-transparent px-3 py-3 text-sm text-slate-800 outline-none placeholder:text-slate-400"
                            >
                        </div>
                    </div>

                    <div class="mb-5">
                        <label for="registerPassword" class="mb-2 block text-xs font-semibold text-slate-600">Password</label>
                        <div class="flex items-center rounded-lg border border-slate-300 transition focus-within:border-red-500 focus-within:ring-2 focus-within:ring-red-100">
                            <i class="fa-solid fa-lock ml-3 text-sm text-slate-400"></i>
                            <input
                                type="password"
                                id="registerPassword"
                                name="password"
                                placeholder="Minimal 8 karakter"
                                minlength="8"
                                required
                                autocomplete="new-password"
                                class="w-full rounded-lg bg-transparent px-3 py-3 text-sm text-slate-800 outline-none placeholder:text-slate-400"
                            >
                            <button type="button" class="toggle-password px-3 text-slate-400 transition hover:text-slate-700" data-target="registerPassword" title="Lihat atau sembunyikan password">
                                <i class="fa-regular fa-eye"></i>
                            </button>
                        </div>
                    </div>

                    <div class="mb-5">
                        <label for="confirmPassword" class="mb-2 block text-xs font-semibold text-slate-600">Confirm Password</label>
                        <div class="flex items-center rounded-lg border border-slate-300 transition focus-within:border-red-500 focus-within:ring-2 focus-within:ring-red-100">
                            <i class="fa-solid fa-lock ml-3 text-sm text-slate-400"></i>
                            <input
                                type="password"
                                id="confirmPassword"
                                name="password_confirmation"
                                placeholder="Ulangi password"
                                minlength="8"
                                required
                                autocomplete="new-password"
                                class="w-full rounded-lg bg-transparent px-3 py-3 text-sm text-slate-800 outline-none placeholder:text-slate-400"
                            >
                            <button type="button" class="toggle-password px-3 text-slate-400 transition hover:text-slate-700" data-target="confirmPassword" title="Lihat atau sembunyikan password">
                                <i class="fa-regular fa-eye"></i>
                            </button>
                        </div>
                    </div>

                    <c:if test="${not empty requestScope.registerError}">
                        <div class="mb-4 rounded-lg bg-red-50 p-3 text-xs text-red-600">
                            <c:out value="${requestScope.registerError}" />
                        </div>
                    </c:if>

                    <button
                        type="submit"
                        class="w-full rounded-lg bg-red-600 py-3 text-sm font-semibold text-white shadow-md shadow-red-600/20 transition hover:bg-red-700 active:scale-[0.99]"
                    >
                        Create Account
                    </button>

                    <div class="my-5 flex items-center gap-3">
                        <div class="h-px flex-1 bg-slate-200"></div>
                        <span class="whitespace-nowrap text-xs text-slate-400">Already have an account?</span>
                        <div class="h-px flex-1 bg-slate-200"></div>
                    </div>

                    <button
                        type="button"
                        id="backToLogin"
                        class="block w-full rounded-lg border border-slate-300 py-2.5 text-center text-sm font-semibold text-slate-700 transition hover:border-slate-400 hover:bg-slate-50"
                    >
                        Sign In
                    </button>
                </form>
            </div>
        </div>
    </main>

    <div
        id="toast"
        role="status"
        aria-live="polite"
        class="fixed bottom-6 left-1/2 z-50 hidden -translate-x-1/2 rounded-lg bg-slate-900 px-5 py-3 text-center text-sm text-white shadow-xl"
    >
        Notifikasi
    </div>

    <script src="${ctx}/assets/js/login.js"></script>
</body>
</html>
