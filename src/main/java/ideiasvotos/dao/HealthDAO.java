package ideiasvotos.dao;

import ideiasvotos.core.Database;

public class HealthDAO {
    public boolean bancoDisponivel() {
        try {
            Database.um("SELECT 1 FROM usuario LIMIT 1", rs -> true);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
