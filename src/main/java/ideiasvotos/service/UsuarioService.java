package ideiasvotos.service;

import ideiasvotos.core.Config;
import ideiasvotos.core.DbException;
import ideiasvotos.core.HttpException;
import ideiasvotos.core.Json;
import ideiasvotos.core.Jwt;
import ideiasvotos.core.Senha;
import ideiasvotos.core.Texto;
import ideiasvotos.dao.TokenRevogadoDAO;
import ideiasvotos.dao.UsuarioDAO;
import ideiasvotos.model.Usuario;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

public class UsuarioService {
    private static final int SENHA_MIN = 6;
    private static final int SENHA_MAX_BYTES = 72;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    public record Login(String token, String tipo, long expiraEm, Usuario usuario) {}

    private final UsuarioDAO dao;
    private final TokenRevogadoDAO revogados;

    public UsuarioService(UsuarioDAO dao, TokenRevogadoDAO revogados) {
        this.dao = dao;
        this.revogados = revogados;
    }

    public Usuario cadastrar(Object nome, Object senha) {
        String n = validarNome(nome);
        String s = validarSenha(senha);

        if (dao.buscarPorNome(n) != null) {
            throw HttpException.conflict("Esse nome de usuário já está em uso");
        }
        Usuario u = new Usuario(null, n, Senha.hash(s));
        try {
            dao.inserir(u);
        } catch (DbException e) {
            if (e.violacaoUnicidade()) {
                throw HttpException.conflict("Esse nome de usuário já está em uso");
            }
            throw e;
        }
        return buscarPorId(u.id);
    }

    public Login login(Object nome, Object senha) {
        if (!(nome instanceof String n) || Texto.trim(n).isEmpty() || !(senha instanceof String s) || s.isEmpty()) {
            throw HttpException.unprocessable("Informe nome e senha");
        }
        Usuario u = dao.buscarPorNome(Texto.trim(n));
        if (u == null) {
            Senha.hash(s);
            throw HttpException.unauthorized("Nome ou senha inválidos");
        }
        if (!Senha.confere(s, u.senha)) {
            throw HttpException.unauthorized("Nome ou senha inválidos");
        }

        long agora = System.currentTimeMillis() / 1000;
        long ttl = Config.jwtTtl();
        byte[] jti = new byte[16];
        ALEATORIO.nextBytes(jti);
        Map<String, Object> claims = Json.obj(
                "iss", Config.jwtEmissor(),
                "sub", String.valueOf(u.id),
                "name", u.nome,
                "iat", agora,
                "nbf", agora,
                "exp", agora + ttl,
                "jti", HexFormat.of().formatHex(jti));
        return new Login(Jwt.codificar(claims, Config.jwtSegredo()), "Bearer", ttl, u);
    }

    public void logout(String token) {
        Map<String, Object> claims = validarToken(token);
        revogados.revogar((String) claims.get("jti"), (Long) claims.get("exp"));
    }

    public Usuario autenticar(String token) {
        Map<String, Object> claims = validarToken(token);
        Usuario u = null;
        try {
            u = dao.buscarPorId(Long.parseLong((String) claims.get("sub")));
        } catch (NumberFormatException e) {

        }
        if (u == null) {
            throw HttpException.unauthorized("Token inválido ou expirado");
        }
        return u;
    }

    private Map<String, Object> validarToken(String token) {
        if (token == null || token.isEmpty()) {
            throw HttpException.unauthorized();
        }
        Map<String, Object> claims = Jwt.decodificar(token, Config.jwtSegredo(), Config.jwtEmissor());
        if (!(claims.get("sub") instanceof String sub) || !Texto.soDigitos(sub) || !(claims.get("jti") instanceof String jti)) {
            throw HttpException.unauthorized("Token inválido");
        }
        if (revogados.estaRevogado(jti)) {
            throw HttpException.unauthorized("Token revogado");
        }
        return claims;
    }

    public Usuario buscarPorId(long id) {
        Usuario u = dao.buscarPorId(id);
        if (u == null) {
            throw HttpException.notFound("Usuário não encontrado");
        }
        return u;
    }

    public List<Usuario> listar() {
        return dao.listar();
    }

    public Usuario atualizar(Usuario logado, Object nome, Object senha) {
        boolean mudaSenha = senha != null && !"".equals(senha);
        if (nome == null && !mudaSenha) {
            throw HttpException.unprocessable("Informe o nome e/ou a senha a atualizar");
        }
        if (nome != null) {
            String n = validarNome(nome);
            Usuario existente = dao.buscarPorNome(n);
            if (existente != null && !existente.id.equals(logado.id)) {
                throw HttpException.conflict("Esse nome de usuário já está em uso");
            }
            logado.nome = n;
        }
        if (mudaSenha) {
            logado.senha = Senha.hash(validarSenha(senha));
        }
        try {
            dao.atualizar(logado);
        } catch (DbException e) {
            if (e.violacaoUnicidade()) {
                throw HttpException.conflict("Esse nome de usuário já está em uso");
            }
            throw e;
        }
        return buscarPorId(logado.id);
    }

    public void excluir(Usuario logado) {
        dao.deletar(logado.id);
    }

    private String validarNome(Object nome) {
        if (!(nome instanceof String bruto)) {
            throw HttpException.unprocessable("Nome é obrigatório");
        }
        String n = Texto.trim(bruto);
        if (n.isEmpty()) {
            throw HttpException.unprocessable("Nome é obrigatório");
        }
        if (Texto.tamanho(n) < 3) {
            throw HttpException.unprocessable("Nome deve ter no mínimo 3 caracteres");
        }
        if (Texto.tamanho(n) > 100) {
            throw HttpException.unprocessable("Nome deve ter no máximo 100 caracteres");
        }
        return n;
    }

    private String validarSenha(Object senha) {
        if (!(senha instanceof String s) || Texto.tamanho(s) < SENHA_MIN) {
            throw HttpException.unprocessable("Senha deve ter no mínimo " + SENHA_MIN + " caracteres");
        }
        if (s.getBytes(StandardCharsets.UTF_8).length > SENHA_MAX_BYTES) {
            throw HttpException.unprocessable("Senha deve ter no máximo " + SENHA_MAX_BYTES + " bytes");
        }
        return s;
    }
}
