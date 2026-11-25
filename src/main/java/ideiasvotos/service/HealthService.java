package ideiasvotos.service;

import ideiasvotos.core.Json;
import ideiasvotos.dao.HealthDAO;

import java.util.Map;

public class HealthService {
    private final HealthDAO dao;

    public HealthService(HealthDAO dao) {
        this.dao = dao;
    }

    public boolean bancoDisponivel() {
        try {
            return dao.bancoDisponivel();
        } catch (RuntimeException e) {
            return false;
        }
    }

    public Map<String, Object> status() {
        boolean banco = bancoDisponivel();
        return Json.obj("status", banco ? "ok" : "indisponivel", "banco", banco ? "ok" : "erro");
    }
}
