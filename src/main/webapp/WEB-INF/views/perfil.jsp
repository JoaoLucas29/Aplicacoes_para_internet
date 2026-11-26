<t:layout titulo="Meu perfil">
    <h1>Meu perfil</h1>
    <p class="meta">Conta criada em <t:data valor="${perfil.data_cadastro}"/></p>

    <form method="post" action="${ctx}/perfil" class="card form estreito">
        <label for="nome">Nome de usuário</label>
        <input id="nome" name="nome" minlength="3" maxlength="100" required value="${fn:escapeXml(perfil.nome)}">

        <label for="senha">Nova senha <small>(deixe em branco para manter a atual)</small></label>
        <input id="senha" name="senha" type="password" minlength="6">

        <label for="confirmar">Confirmar nova senha</label>
        <input id="confirmar" name="confirmar" type="password" minlength="6">

        <button type="submit" class="btn">Salvar</button>
    </form>

    <h2>Minhas ideias (${fn:length(ideias)})</h2>
    <c:if test="${empty ideias}"><p class="vazio">Você ainda não publicou ideias.</p></c:if>
    <c:forEach var="i" items="${ideias}">
        <div class="card linha">
            <a href="${ctx}/ideias/${i.id}"><c:out value="${i.titulo}"/></a>
            <span class="meta">▲ ${i.total_votos}</span>
        </div>
    </c:forEach>

    <h2>Zona de perigo</h2>
    <form method="post" action="${ctx}/perfil/excluir" class="card"
          onsubmit="return confirm('Excluir sua conta? Suas ideias, votos e comentários serão apagados e isso não pode ser desfeito.')">
        <p>Excluir a conta apaga também todas as suas ideias, votos e comentários.</p>
        <button type="submit" class="btn perigo">Excluir minha conta</button>
    </form>
</t:layout>
