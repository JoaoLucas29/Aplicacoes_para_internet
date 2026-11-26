package ideiasvotos.dao;

import ideiasvotos.api.ApiClient;
import ideiasvotos.api.Json;

import java.util.Map;

public class AuthApiDAO {

    @SuppressWarnings("unchecked")
    public Map<String, Object> login(String nome, String senha) {
        return (Map<String, Object>) ApiClient.post("/login", Json.obj("nome", nome, "senha", senha), null);
    }

    public void cadastrar(String nome, String senha) {
        ApiClient.post("/usuarios", Json.obj("nome", nome, "senha", senha), null);
    }

    public void logout(String jwt) {
        ApiClient.post("/logout", null, jwt);
    }
}
