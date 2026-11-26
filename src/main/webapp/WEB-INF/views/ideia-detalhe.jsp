<c:set var="dono" value="${not empty sessionScope.usuario and sessionScope.usuario.id == ideia.autor.id}"/>
<t:layout titulo="${ideia.titulo}">
    <p><a href="${ctx}/ideias">← Voltar para as ideias</a></p>

    <article class="card detalhe">
        <h1><c:out value="${ideia.titulo}"/></h1>
        <p class="meta">por <strong><c:out value="${ideia.autor.nome}"/></strong> · <t:data valor="${ideia.data_criacao}"/></p>
        <p class="texto"><c:out value="${ideia.descricao}"/></p>

        <div class="acoes">
            <span class="contador">▲ <strong>${ideia.total_votos}</strong> ${ideia.total_votos == 1 ? 'voto' : 'votos'}</span>
            <form method="post" action="${ctx}/ideias/${ideia.id}/votar" class="inline">
                <button type="submit" class="btn">Votar</button>
            </form>
            <form method="post" action="${ctx}/ideias/${ideia.id}/desvotar" class="inline">
                <button type="submit" class="btn secundario">Remover meu voto</button>
            </form>
            <c:if test="${dono}">
                <a class="btn secundario" href="${ctx}/ideias/${ideia.id}/editar">Editar</a>
                <form method="post" action="${ctx}/ideias/${ideia.id}/excluir" class="inline"
                      onsubmit="return confirm('Excluir esta ideia? Votos e comentários também serão apagados.')">
                    <button type="submit" class="btn perigo">Excluir</button>
                </form>
            </c:if>
        </div>
    </article>

    <section id="comentarios">
        <h2>Comentários (${fn:length(comentarios)})</h2>

        <c:choose>
            <c:when test="${not empty sessionScope.usuario}">
                <form method="post" action="${ctx}/ideias/${ideia.id}/comentarios" class="card form">
                    <label for="texto">Escreva um comentário</label>
                    <textarea id="texto" name="texto" rows="3" maxlength="500" required></textarea>
                    <button type="submit" class="btn">Comentar</button>
                </form>
            </c:when>
            <c:otherwise>
                <p class="vazio"><a href="${ctx}/login">Entre</a> para votar e comentar.</p>
            </c:otherwise>
        </c:choose>

        <c:if test="${empty comentarios}"><p class="vazio">Ainda não há comentários.</p></c:if>

        <c:forEach var="c" items="${comentarios}">
            <div class="card comentario">
                <p class="meta"><strong><c:out value="${c.autor.nome}"/></strong> · <t:data valor="${c.data_comentario}"/></p>
                <p class="texto"><c:out value="${c.texto}"/></p>
                <c:if test="${not empty sessionScope.usuario and sessionScope.usuario.id == c.autor.id}">
                    <div class="acoes">
                        <details>
                            <summary>Editar</summary>
                            <form method="post" action="${ctx}/comentarios/${c.id}/editar" class="form">
                                <input type="hidden" name="ideiaId" value="${ideia.id}">
                                <textarea name="texto" rows="3" maxlength="500" required><c:out value="${c.texto}"/></textarea>
                                <button type="submit" class="btn">Salvar</button>
                            </form>
                        </details>
                        <form method="post" action="${ctx}/comentarios/${c.id}/excluir" class="inline"
                              onsubmit="return confirm('Excluir este comentário?')">
                            <input type="hidden" name="ideiaId" value="${ideia.id}">
                            <button type="submit" class="link perigo-texto">Excluir</button>
                        </form>
                    </div>
                </c:if>
            </div>
        </c:forEach>
    </section>
</t:layout>
