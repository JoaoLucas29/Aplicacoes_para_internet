<%@ tag language="java" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="titulo" required="false" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:if test="${not empty titulo}"><c:out value="${titulo}"/> · </c:if>Ideias &amp; Votos</title>
    <link rel="stylesheet" href="${ctx}/static/style.css">
</head>
<body>
<header class="topo">
    <div class="wrap">
        <a class="marca" href="${ctx}/ideias">💡 Ideias &amp; Votos</a>
        <nav>
            <a href="${ctx}/ideias">Ideias</a>
            <c:choose>
                <c:when test="${not empty sessionScope.usuario}">
                    <a href="${ctx}/ideias?minhas=1">Minhas</a>
                    <a href="${ctx}/ideias/nova" class="btn">+ Nova ideia</a>
                    <a href="${ctx}/perfil"><c:out value="${sessionScope.usuario.nome}"/></a>
                    <form method="post" action="${ctx}/logout" class="inline">
                        <button type="submit" class="link">Sair</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <a href="${ctx}/login">Entrar</a>
                    <a href="${ctx}/cadastro" class="btn">Criar conta</a>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>

<main class="wrap">
    <c:if test="${not empty sessionScope.flash_ok}">
        <div class="alerta ok"><c:out value="${sessionScope.flash_ok}"/></div>
        <c:remove var="flash_ok" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flash_erro}">
        <div class="alerta erro"><c:out value="${sessionScope.flash_erro}"/></div>
        <c:remove var="flash_erro" scope="session"/>
    </c:if>
    <c:if test="${not empty requestScope.erro}">
        <div class="alerta erro"><c:out value="${requestScope.erro}"/></div>
    </c:if>

    <jsp:doBody/>
</main>

<footer class="rodape wrap">Ideias &amp; Votos · front JSP consumindo a API REST em PHP</footer>
</body>
</html>
