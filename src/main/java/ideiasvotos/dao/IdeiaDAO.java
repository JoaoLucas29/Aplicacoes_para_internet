package ideiasvotos.dao;

import ideiasvotos.core.Database;
import ideiasvotos.model.Ideia;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class IdeiaDAO {
    private static final String SELECT =
            "SELECT i.id, i.titulo, i.descricao, i.usuario_id, u.nome AS autor_nome, "
            + "DATE_FORMAT(i.data_criacao, '%Y-%m-%d %H:%i:%s') AS data_criacao, "
            + "(SELECT COUNT(*) FROM voto v WHERE v.ideia_id = i.id) AS total_votos "
            + "FROM ideia i JOIN usuario u ON i.usuario_id = u.id";

    private static Ideia mapear(ResultSet rs) throws SQLException {
        return new Ideia(rs.getLong("id"), rs.getString("titulo"), rs.getString("descricao"), rs.getLong("usuario_id"),
                rs.getString("autor_nome"), rs.getString("data_criacao"), rs.getLong("total_votos"));
    }

    public void inserir(Ideia i) {
        i.id = Database.inserir("INSERT INTO ideia (titulo, descricao, usuario_id) VALUES (?, ?, ?)",
                i.titulo, i.descricao, i.autorId);
    }

    public Ideia buscarPorId(long id) {
        return Database.um(SELECT + " WHERE i.id = ?", IdeiaDAO::mapear, id);
    }

    public List<Ideia> listar(String ordem, Long usuarioId) {
        String order = "recentes".equals(ordem)
                ? " ORDER BY i.data_criacao DESC, i.id DESC"
                : " ORDER BY total_votos DESC, i.data_criacao DESC, i.id DESC";
        if (usuarioId != null) {
            return Database.listar(SELECT + " WHERE i.usuario_id = ?" + order, IdeiaDAO::mapear, usuarioId);
        }
        return Database.listar(SELECT + order, IdeiaDAO::mapear);
    }

    public void atualizar(Ideia i) {
        Database.executar("UPDATE ideia SET titulo = ?, descricao = ? WHERE id = ?", i.titulo, i.descricao, i.id);
    }

    public void deletar(long id) {
        Database.executar("DELETE FROM ideia WHERE id = ?", id);
    }
}
