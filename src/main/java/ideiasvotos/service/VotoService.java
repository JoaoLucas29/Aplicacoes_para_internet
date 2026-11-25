package ideiasvotos.service;

import ideiasvotos.core.DbException;
import ideiasvotos.core.HttpException;
import ideiasvotos.dao.VotoDAO;
import ideiasvotos.model.Usuario;

public class VotoService {
    private final VotoDAO dao;
    private final IdeiaService ideias;

    public VotoService(VotoDAO dao, IdeiaService ideias) {
        this.dao = dao;
        this.ideias = ideias;
    }

    /** @return total de votos da ideia após votar */
    public long votar(long ideiaId, Usuario usuario) {
        ideias.buscarPorId(ideiaId);
        if (dao.jaVotou(ideiaId, usuario.id)) {
            throw HttpException.conflict("Usuário já votou nessa ideia");
        }
        try {
            dao.inserir(ideiaId, usuario.id);
        } catch (DbException e) {
            if (e.violacaoUnicidade()) {
                throw HttpException.conflict("Usuário já votou nessa ideia");
            }
            throw e;
        }
        return dao.contar(ideiaId);
    }

    public long removerVoto(long ideiaId, Usuario usuario) {
        ideias.buscarPorId(ideiaId);
        if (!dao.jaVotou(ideiaId, usuario.id)) {
            throw HttpException.conflict("Usuário ainda não votou nessa ideia");
        }
        dao.remover(ideiaId, usuario.id);
        return dao.contar(ideiaId);
    }
}
