package ideiasvotos.dao;

import ideiasvotos.core.Database;

public class TokenRevogadoDAO {
    /** @param expiraEm instante (epoch, segundos) em que o token expiraria naturalmente */
    public void revogar(String jti, long expiraEm) {
        Database.executar("DELETE FROM token_revogado WHERE expira_em < NOW()");
        Database.executar("INSERT IGNORE INTO token_revogado (jti, expira_em) VALUES (?, FROM_UNIXTIME(?))", jti, expiraEm);
    }

    public boolean estaRevogado(String jti) {
        return Database.um("SELECT 1 FROM token_revogado WHERE jti = ?", rs -> true, jti) != null;
    }
}
