package ideiasvotos.dao;

import ideiasvotos.api.ApiClient;
import ideiasvotos.api.Json;

public class ComentarioApiDAO {

    public Object listarPorIdeia(String ideiaId) {
        return ApiClient.get("/ideias/" + ideiaId + "/comentarios", null);
    }

    public Object criar(String ideiaId, String texto, String jwt) {
        return ApiClient.post("/ideias/" + ideiaId + "/comentarios", Json.obj("texto", texto), jwt);
    }

    public Object atualizar(String id, String texto, String jwt) {
        return ApiClient.put("/comentarios/" + id, Json.obj("texto", texto), jwt);
    }

    public void excluir(String id, String jwt) {
        ApiClient.delete("/comentarios/" + id, jwt);
    }
}
