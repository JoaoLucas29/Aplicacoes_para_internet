package ideiasvotos.service;

import ideiasvotos.core.HttpException;
import ideiasvotos.core.Texto;
import ideiasvotos.dao.IdeiaDAO;
import ideiasvotos.model.Ideia;
import ideiasvotos.model.Usuario;

import java.util.List;
import java.util.Map;

public class IdeiaService {
    private final IdeiaDAO dao;

    public IdeiaService(IdeiaDAO dao) {
        this.dao = dao;
    }

    public Ideia criar(Usuario autor, Map<String, Object> dados) {
        String[] campos = validar(dados);
        Ideia ideia = new Ideia(null, campos[0], campos[1], autor.id);
        dao.inserir(ideia);
        return buscarPorId(ideia.id);
    }

    public List<Ideia> listar(String ordem, String usuarioId) {
        String o = (ordem == null || ordem.isEmpty()) ? "votos" : ordem;
        if (!o.equals("votos") && !o.equals("recentes")) {
            throw HttpException.badRequest("Parâmetro 'ordem' deve ser 'votos' ou 'recentes'");
        }
        Long idAutor = null;
        if (usuarioId != null && !usuarioId.isEmpty()) {
            if (!Texto.soDigitos(usuarioId)) {
                throw HttpException.badRequest("Parâmetro 'usuario_id' inválido");
            }
            idAutor = paraLong(usuarioId);
        }
        return dao.listar(o, idAutor);
    }

    public Ideia buscarPorId(long id) {
        Ideia ideia = dao.buscarPorId(id);
        if (ideia == null) {
            throw HttpException.notFound("Ideia não encontrada");
        }
        return ideia;
    }

    public Ideia atualizar(long id, Map<String, Object> dados, Usuario logado) {
        Ideia existente = buscarPorId(id);
        if (!existente.autorId.equals(logado.id)) {
            throw HttpException.forbidden("Você só pode editar suas próprias ideias");
        }
        String[] campos = validar(dados);
        existente.titulo = campos[0];
        existente.descricao = campos[1];
        dao.atualizar(existente);
        return buscarPorId(id);
    }

    public void excluir(long id, Usuario logado) {
        Ideia existente = buscarPorId(id);
        if (!existente.autorId.equals(logado.id)) {
            throw HttpException.forbidden("Você só pode excluir suas próprias ideias");
        }
        dao.deletar(id);
    }

    /** @return {título, descrição} já aparados e validados */
    private String[] validar(Map<String, Object> dados) {
        for (String campo : new String[] {"titulo", "descricao"}) {
            Object v = dados.get(campo);
            if (v != null && !(v instanceof String)) {
                throw HttpException.unprocessable("Campo '" + campo + "' deve ser texto");
            }
        }
        String titulo = Texto.trim(dados.get("titulo") instanceof String t ? t : "");
        String descricao = Texto.trim(dados.get("descricao") instanceof String d ? d : "");
        if (titulo.isEmpty()) {
            throw HttpException.unprocessable("Título é obrigatório");
        }
        if (Texto.tamanho(titulo) > 150) {
            throw HttpException.unprocessable("Título deve ter no máximo 150 caracteres");
        }
        if (descricao.isEmpty()) {
            throw HttpException.unprocessable("Descrição é obrigatória");
        }
        return new String[] {titulo, descricao};
    }

    static long paraLong(String digitos) {
        try {
            return Long.parseLong(digitos);
        } catch (NumberFormatException e) {
            return Long.MAX_VALUE;
        }
    }
}
