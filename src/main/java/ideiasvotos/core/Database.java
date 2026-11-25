package ideiasvotos.core;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class Database {
    private static final ThreadLocal<Connection> ATUAL = new ThreadLocal<>();

    @FunctionalInterface
    public interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    private Database() {}

    public static Connection conexao() {
        try {
            Connection c = ATUAL.get();
            if (c == null || c.isClosed()) {
                c = DriverManager.getConnection(Config.jdbcUrl(), Config.dbUsuario(), Config.dbSenha());
                ATUAL.set(c);
            }
            return c;
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static void fechar() {
        Connection c = ATUAL.get();
        ATUAL.remove();
        if (c != null) {
            try {
                c.close();
            } catch (SQLException ignorada) {

            }
        }
    }

    public static <T> List<T> listar(String sql, Mapeador<T> mapeador, Object... params) {
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> r = new ArrayList<>();
                while (rs.next()) r.add(mapeador.mapear(rs));
                return r;
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static <T> T um(String sql, Mapeador<T> mapeador, Object... params) {
        List<T> r = listar(sql, mapeador, params);
        return r.isEmpty() ? null : r.get(0);
    }

    public static long inserir(String sql, Object... params) {
        try (PreparedStatement ps = conexao().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static int executar(String sql, Object... params) {
        try (PreparedStatement ps = conexao().prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }
}
