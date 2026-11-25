package ideiasvotos.controller;

import ideiasvotos.core.Json;
import ideiasvotos.core.Request;
import ideiasvotos.core.Response;
import ideiasvotos.model.Usuario;
import ideiasvotos.service.UsuarioService;
import ideiasvotos.service.VotoService;

public class VotoController extends BaseController {
    private final VotoService service;

    public VotoController(VotoService service, UsuarioService usuarios) {
        super(usuarios);
        this.service = service;
    }

    public Response votar(Request req) {
        Usuario usuario = usuarioLogado(req);
        long id = idDaRota(req);
        long total = service.votar(id, usuario);
        return Response.of(201, Json.obj("ideia_id", id, "total_votos", total));
    }

    public Response removerVoto(Request req) {
        Usuario usuario = usuarioLogado(req);
        long id = idDaRota(req);
        long total = service.removerVoto(id, usuario);
        return Response.of(200, Json.obj("ideia_id", id, "total_votos", total));
    }
}
