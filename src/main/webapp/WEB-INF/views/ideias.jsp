<c:set var="sufixo" value="${minhas ? '&amp;minhas=1' : ''}"/>
<t:layout titulo="${minhas ? 'Minhas ideias' : 'Ideias'}">
    <div class="cabecalho">
        <h1>${minhas ? 'Minhas ideias' : 'Ideias'}</h1>
        <div class="filtros">
            <a class="${ordem eq 'votos' ? 'ativo' : ''}" href="${ctx}/ideias?ordem=votos${sufixo}">Mais votadas</a>
            <a class="${ordem eq 'recentes' ? 'ativo' : ''}" href="${ctx}/ideias?ordem=recentes${sufixo}">Mais recentes</a>
        </div>
    </div>

    <c:if test="${empty ideias}">
        <p class="vazio">Nenhuma ideia por aqui ainda. <a href="${ctx}/ideias/nova">Que tal publicar a primeira?</a></p>
    </c:if>

    <c:forEach var="i" items="${ideias}">
        <article class="card ideia">
            <form method="post" action="${ctx}/ideias/${i.id}/votar" class="votos">
                <input type="hidden" name="retorno" value="/ideias?ordem=${ordem}${sufixo}">
                <button type="submit" class="voto-btn" title="Votar nesta ideia">▲</button>
                <strong>${i.total_votos}</strong>
                <small>${i.total_votos == 1 ? 'voto' : 'votos'}</small>
            </form>
            <div class="corpo">
                <h2><a href="${ctx}/ideias/${i.id}"><c:out value="${i.titulo}"/></a></h2>
                <p class="resumo"><c:out value="${i.descricao}"/></p>
                <p class="meta">por <strong><c:out value="${i.autor.nome}"/></strong> · <t:data valor="${i.data_criacao}"/></p>
            </div>
        </article>
    </c:forEach>
</t:layout>
