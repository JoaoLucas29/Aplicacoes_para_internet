package ideiasvotos.service;

import ideiasvotos.core.HttpException;
import ideiasvotos.core.Texto;
import ideiasvotos.dao.ComentarioDAO;
import ideiasvotos.model.Comentario;
import ideiasvotos.model.Usuario;

import java.util.List;
import java.util.Map;

public class ComentarioService {
    private static final int MAX = 500;

    private final ComentarioDAO dao;
    private final IdeiaService ideias;

    public ComentarioService(ComentarioDAO dao, IdeiaService ideias) {
        this.dao = dao;
        this.ideias = ideias;
    }

    public Comentario comentar(long ideiaId, Usuario autor, Map<String, Object> dados) {
        ideias.buscarPorId(ideiaId);
        String texto = validarTexto(dados.get("texto"));
        Comentario c = new Comentario(null, texto, ideiaId, autor.id);
        dao.inserir(c);
        return buscarPorId(c.id);
    }

    public List<Comentario> listarPorIdeia(long ideiaId) {
        ideias.buscarPorId(ideiaId);
        return dao.listarPorIdeia(ideiaId);
    }

    public Comentario buscarPorId(long id) {
        Comentario c = dao.buscarPorId(id);
        if (c == null) {
            throw HttpException.notFound("Comentário não encontrado");
        }
        return c;
    }

    public Comentario atualizar(long id, Map<String, Object> dados, Usuario logado) {
        Comentario c = buscarPorId(id);
        if (!c.autorId.equals(logado.id)) {
            throw HttpException.forbidden("Você só pode editar seus próprios comentários");
        }
        c.texto = validarTexto(dados.get("texto"));
        dao.atualizar(c);
        return buscarPorId(id);
    }

    public void excluir(long id, Usuario logado) {
        Comentario c = buscarPorId(id);
        if (!c.autorId.equals(logado.id)) {
            throw HttpException.forbidden("Você só pode excluir seus próprios comentários");
        }
        dao.deletar(id);
    }

    private String validarTexto(Object bruto) {
        if (bruto != null && !(bruto instanceof String)) {
            throw HttpException.unprocessable("Campo 'texto' deve ser texto");
        }
        String texto = Texto.trim(bruto == null ? "" : (String) bruto);
        if (texto.isEmpty()) {
            throw HttpException.unprocessable("Comentário não pode ser vazio");
        }
        if (Texto.tamanho(texto) > MAX) {
            throw HttpException.unprocessable("Comentário muito longo (máx. " + MAX + " caracteres)");
        }
        return texto;
    }
}
