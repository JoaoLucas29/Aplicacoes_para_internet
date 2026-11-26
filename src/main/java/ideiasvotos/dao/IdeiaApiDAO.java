package ideiasvotos.dao;

import ideiasvotos.api.ApiClient;
import ideiasvotos.api.Json;

public class IdeiaApiDAO {

    public Object listar(String ordem, Long usuarioId) {
        String q = "?ordem=" + ordem + (usuarioId != null ? "&usuario_id=" + usuarioId : "");
        return ApiClient.get("/ideias" + q, null);
    }

    public Object buscar(String id) {
        return ApiClient.get("/ideias/" + id, null);
    }

    public Object criar(String titulo, String descricao, String jwt) {
        return ApiClient.post("/ideias", Json.obj("titulo", titulo, "descricao", descricao), jwt);
    }

    public Object atualizar(String id, String titulo, String descricao, String jwt) {
        return ApiClient.put("/ideias/" + id, Json.obj("titulo", titulo, "descricao", descricao), jwt);
    }

    public void excluir(String id, String jwt) {
        ApiClient.delete("/ideias/" + id, jwt);
    }

    public void votar(String id, String jwt) {
        ApiClient.post("/ideias/" + id + "/votos", null, jwt);
    }

    public void removerVoto(String id, String jwt) {
        ApiClient.delete("/ideias/" + id + "/votos", jwt);
    }
}
