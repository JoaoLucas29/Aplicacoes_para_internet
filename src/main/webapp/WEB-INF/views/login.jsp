<t:layout titulo="Entrar">
    <h1>Entrar</h1>
    <form method="post" action="${ctx}/login" class="card form estreito">
        <label for="nome">Nome de usuário</label>
        <input id="nome" name="nome" required autofocus value="${fn:escapeXml(nome)}">

        <label for="senha">Senha</label>
        <input id="senha" name="senha" type="password" required>

        <button type="submit" class="btn">Entrar</button>
        <p class="meta">Ainda não tem conta? <a href="${ctx}/cadastro">Cadastre-se</a>.</p>
    </form>
</t:layout>
