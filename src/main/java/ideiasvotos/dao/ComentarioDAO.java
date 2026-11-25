package ideiasvotos.dao;

import ideiasvotos.core.Database;
import ideiasvotos.model.Comentario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ComentarioDAO {
    private static final String SELECT =
            "SELECT c.id, c.texto, c.ideia_id, c.usuario_id, u.nome AS autor_nome, "
            + "DATE_FORMAT(c.data_comentario, '%Y-%m-%d %H:%i:%s') AS data_comentario "
            + "FROM comentario c JOIN usuario u ON c.usuario_id = u.id";

    private static Comentario mapear(ResultSet rs) throws SQLException {
        return new Comentario(rs.getLong("id"), rs.getString("texto"), rs.getLong("ideia_id"), rs.getLong("usuario_id"),
                rs.getString("autor_nome"), rs.getString("data_comentario"));
    }

    public void inserir(Comentario c) {
        c.id = Database.inserir("INSERT INTO comentario (texto, ideia_id, usuario_id) VALUES (?, ?, ?)",
                c.texto, c.ideiaId, c.autorId);
    }

    public Comentario buscarPorId(long id) {
        return Database.um(SELECT + " WHERE c.id = ?", ComentarioDAO::mapear, id);
    }

    public List<Comentario> listarPorIdeia(long ideiaId) {
        return Database.listar(SELECT + " WHERE c.ideia_id = ? ORDER BY c.data_comentario ASC, c.id ASC",
                ComentarioDAO::mapear, ideiaId);
    }

    public void atualizar(Comentario c) {
        Database.executar("UPDATE comentario SET texto = ? WHERE id = ?", c.texto, c.id);
    }

    public void deletar(long id) {
        Database.executar("DELETE FROM comentario WHERE id = ?", id);
    }
}
