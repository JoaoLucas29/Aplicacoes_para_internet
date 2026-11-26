<t:layout titulo="Criar conta">
    <h1>Criar conta</h1>
    <form method="post" action="${ctx}/cadastro" class="card form estreito">
        <label for="nome">Nome de usuário <small>(mín. 3 caracteres)</small></label>
        <input id="nome" name="nome" minlength="3" maxlength="100" required autofocus value="${fn:escapeXml(nome)}">

        <label for="senha">Senha <small>(mín. 6 caracteres)</small></label>
        <input id="senha" name="senha" type="password" minlength="6" required>

        <label for="confirmar">Confirmar senha</label>
        <input id="confirmar" name="confirmar" type="password" minlength="6" required>

        <button type="submit" class="btn">Criar conta</button>
        <p class="meta">Já tem conta? <a href="${ctx}/login">Entre</a>.</p>
    </form>
</t:layout>
