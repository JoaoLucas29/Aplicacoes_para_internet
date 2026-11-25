package ideiasvotos.dao;

import ideiasvotos.core.Database;

public class VotoDAO {
    public void inserir(long ideiaId, long usuarioId) {
        Database.executar("INSERT INTO voto (ideia_id, usuario_id) VALUES (?, ?)", ideiaId, usuarioId);
    }

    public boolean jaVotou(long ideiaId, long usuarioId) {
        return Database.um("SELECT 1 FROM voto WHERE ideia_id = ? AND usuario_id = ?", rs -> true, ideiaId, usuarioId) != null;
    }

    public long contar(long ideiaId) {
        Long total = Database.um("SELECT COUNT(*) FROM voto WHERE ideia_id = ?", rs -> rs.getLong(1), ideiaId);
        return total == null ? 0 : total;
    }

    public void remover(long ideiaId, long usuarioId) {
        Database.executar("DELETE FROM voto WHERE ideia_id = ? AND usuario_id = ?", ideiaId, usuarioId);
    }
}
