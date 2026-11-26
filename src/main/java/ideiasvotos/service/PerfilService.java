package ideiasvotos.service;

import ideiasvotos.dao.IdeiaApiDAO;
import ideiasvotos.dao.UsuarioApiDAO;

import java.util.Map;

public class PerfilService {
    private final UsuarioApiDAO usuarios = new UsuarioApiDAO();
    private final IdeiaApiDAO ideias = new IdeiaApiDAO();

    public Object perfil(String jwt) {
        return usuarios.perfil(jwt);
    }

    public Object ideiasDoUsuario(Object usuarioId) {
        return ideias.listar("recentes", usuarioId instanceof Number n ? n.longValue() : null);
    }

    public Object atualizar(Map<String, Object> corpo, String jwt) {
        return usuarios.atualizar(corpo, jwt);
    }

    public void excluirConta(String jwt) {
        usuarios.excluir(jwt);
    }
}
