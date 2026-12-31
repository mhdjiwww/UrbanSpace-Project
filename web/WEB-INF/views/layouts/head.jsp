<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>
    <c:out value="${empty param.title ? 'Urban Space - Ideal Untuk Mahasiswa' : param.title}" />
</title>

<link rel="icon" type="image/png"
      href="${ctx}/assets/images/logo-urbanspace.png">

<!-- Google Fonts -->
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700;800&display=swap"
      rel="stylesheet">

<!-- Font Awesome -->
<link rel="stylesheet"
      href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">

<!-- Tailwind CSS hasil build asli Laravel -->
<link rel="stylesheet"
      href="${ctx}/assets/build/app-DbIxu3dR.css">

<!-- JavaScript hasil build asli Laravel -->
<script src="${ctx}/assets/build/app-BRb90cA6.js"
        defer></script>
