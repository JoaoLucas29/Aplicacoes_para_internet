package ideiasvotos.controller;

import ideiasvotos.core.Json;
import ideiasvotos.core.Request;
import ideiasvotos.core.Response;
import ideiasvotos.model.Usuario;
import ideiasvotos.service.UsuarioService;

import java.util.List;
import java.util.Map;

public class UsuarioController extends BaseController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        super(service);
        this.service = service;
    }

    public Response cadastrar(Request req) {
        Map<String, Object> b = req.body();
        Usuario u = service.cadastrar(b.get("nome"), b.get("senha"));
        return Response.of(201, u.toMap());
    }

    public Response login(Request req) {
        Map<String, Object> b = req.body();
        UsuarioService.Login r = service.login(b.get("nome"), b.get("senha"));
        return Response.of(200, Json.obj(
                "token", r.token(),
                "tipo", r.tipo(),
                "expira_em", r.expiraEm(),
                "usuario", r.usuario().toMap()));
    }

    public Response logout(Request req) {
        usuarioLogado(req);
        service.logout(req.bearerToken());
        return Response.vazia(204);
    }

    public Response perfil(Request req) {
        return Response.of(200, usuarioLogado(req).toMap());
    }

    public Response atualizar(Request req) {
        Usuario logado = usuarioLogado(req);
        Map<String, Object> b = req.body();
        return Response.of(200, service.atualizar(logado, b.get("nome"), b.get("senha")).toMap());
    }

    public Response excluir(Request req) {
        service.excluir(usuarioLogado(req));
        return Response.vazia(204);
    }

    public Response listar(Request req) {
        usuarioLogado(req);
        List<Map<String, Object>> lista = service.listar().stream().map(Usuario::toMap).toList();
        return Response.of(200, lista);
    }

    public Response buscar(Request req) {
        usuarioLogado(req);
        return Response.of(200, service.buscarPorId(idDaRota(req)).toMap());
    }
}
