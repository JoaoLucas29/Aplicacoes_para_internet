package ideiasvotos.dao;

import ideiasvotos.api.ApiClient;

import java.util.Map;

public class UsuarioApiDAO {

    public Object perfil(String jwt) {
        return ApiClient.get("/usuarios/me", jwt);
    }

    public Object atualizar(Map<String, Object> corpo, String jwt) {
        return ApiClient.put("/usuarios/me", corpo, jwt);
    }

    public void excluir(String jwt) {
        ApiClient.delete("/usuarios/me", jwt);
    }
}
