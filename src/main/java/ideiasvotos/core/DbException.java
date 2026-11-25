package ideiasvotos.core;

import java.sql.SQLException;

public class DbException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private static final int ERRO_MYSQL_DUPLICADO = 1062;

    public DbException(SQLException causa) {
        super(causa.getMessage(), causa);
    }

    public boolean violacaoUnicidade() {
        return getCause() instanceof SQLException e && e.getErrorCode() == ERRO_MYSQL_DUPLICADO;
    }
}
