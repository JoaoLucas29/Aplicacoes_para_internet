<c:set var="editando" value="${modo eq 'editar'}"/>
<c:choose>
    <c:when test="${editando}">
        <c:set var="acao" value="${ctx}/ideias/${ideia.id}/editar"/>
        <c:set var="cancelar" value="${ctx}/ideias/${ideia.id}"/>
    </c:when>
    <c:otherwise>
        <c:set var="acao" value="${ctx}/ideias"/>
        <c:set var="cancelar" value="${ctx}/ideias"/>
    </c:otherwise>
</c:choose>
<t:layout titulo="${editando ? 'Editar ideia' : 'Nova ideia'}">
    <h1>${editando ? 'Editar ideia' : 'Nova ideia'}</h1>

    <form method="post" action="${acao}" class="card form">
        <label for="titulo">Título</label>
        <input id="titulo" name="titulo" maxlength="150" required value="${fn:escapeXml(ideia.titulo)}">

        <label for="descricao">Descrição</label>
        <textarea id="descricao" name="descricao" rows="8" required>${fn:escapeXml(ideia.descricao)}</textarea>

        <div class="acoes">
            <button type="submit" class="btn">${editando ? 'Salvar alterações' : 'Publicar'}</button>
            <a class="btn secundario" href="${cancelar}">Cancelar</a>
        </div>
    </form>
</t:layout>
