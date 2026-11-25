package ideiasvotos.dao;

import ideiasvotos.core.Database;
import ideiasvotos.model.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UsuarioDAO {
    private static final String SELECT =
            "SELECT id, nome, senha, DATE_FORMAT(data_cadastro, '%Y-%m-%d %H:%i:%s') AS data_cadastro FROM usuario";

    private static Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(rs.getLong("id"), rs.getString("nome"), rs.getString("senha"), rs.getString("data_cadastro"));
    }

    public void inserir(Usuario u) {
        u.id = Database.inserir("INSERT INTO usuario (nome, senha) VALUES (?, ?)", u.nome, u.senha);
    }

    public Usuario buscarPorId(long id) {
        return Database.um(SELECT + " WHERE id = ?", UsuarioDAO::mapear, id);
    }

    public Usuario buscarPorNome(String nome) {
        return Database.um(SELECT + " WHERE nome = ?", UsuarioDAO::mapear, nome);
    }

    public List<Usuario> listar() {
        return Database.listar(SELECT + " ORDER BY nome", UsuarioDAO::mapear);
    }

    public void atualizar(Usuario u) {
        Database.executar("UPDATE usuario SET nome = ?, senha = ? WHERE id = ?", u.nome, u.senha, u.id);
    }

    public void deletar(long id) {
        Database.executar("DELETE FROM usuario WHERE id = ?", id);
    }
}
