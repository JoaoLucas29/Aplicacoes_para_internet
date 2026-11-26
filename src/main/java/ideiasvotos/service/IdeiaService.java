package ideiasvotos.service;

import ideiasvotos.dao.ComentarioApiDAO;
import ideiasvotos.dao.IdeiaApiDAO;

import java.util.Map;

public class IdeiaService {
    private final IdeiaApiDAO ideias = new IdeiaApiDAO();
    private final ComentarioApiDAO comentarios = new ComentarioApiDAO();

    public Object listar(String ordem, Long usuarioId) {
        return ideias.listar("recentes".equals(ordem) ? "recentes" : "votos", usuarioId);
    }

    public Object buscar(String id) {
        return ideias.buscar(id);
    }

    public Object comentariosDaIdeia(String id) {
        return comentarios.listarPorIdeia(id);
    }

    public Map<String, Object> criar(String titulo, String descricao, String jwt) {
        @SuppressWarnings("unchecked")
        Map<String, Object> nova = (Map<String, Object>) ideias.criar(titulo, descricao, jwt);
        return nova;
    }

    public void atualizar(String id, String titulo, String descricao, String jwt) {
        ideias.atualizar(id, titulo, descricao, jwt);
    }

    public void excluir(String id, String jwt) {
        ideias.excluir(id, jwt);
    }

    public void votar(String id, String jwt) {
        ideias.votar(id, jwt);
    }

    public void removerVoto(String id, String jwt) {
        ideias.removerVoto(id, jwt);
    }

    public void comentar(String ideiaId, String texto, String jwt) {
        comentarios.criar(ideiaId, texto, jwt);
    }

    public void editarComentario(String id, String texto, String jwt) {
        comentarios.atualizar(id, texto, jwt);
    }

    public void excluirComentario(String id, String jwt) {
        comentarios.excluir(id, jwt);
    }
}
