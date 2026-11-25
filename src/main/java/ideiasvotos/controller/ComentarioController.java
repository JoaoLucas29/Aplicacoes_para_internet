package ideiasvotos.controller;

import ideiasvotos.core.Request;
import ideiasvotos.core.Response;
import ideiasvotos.model.Comentario;
import ideiasvotos.model.Usuario;
import ideiasvotos.service.ComentarioService;
import ideiasvotos.service.UsuarioService;

import java.util.List;
import java.util.Map;

public class ComentarioController extends BaseController {
    private final ComentarioService service;

    public ComentarioController(ComentarioService service, UsuarioService usuarios) {
        super(usuarios);
        this.service = service;
    }

    public Response listarPorIdeia(Request req) {
        List<Map<String, Object>> lista = service.listarPorIdeia(idDaRota(req))
                .stream().map(Comentario::toMap).toList();
        return Response.of(200, lista);
    }

    public Response buscar(Request req) {
        return Response.of(200, service.buscarPorId(idDaRota(req)).toMap());
    }

    public Response criar(Request req) {
        Usuario autor = usuarioLogado(req);
        return Response.of(201, service.comentar(idDaRota(req), autor, req.body()).toMap());
    }

    public Response atualizar(Request req) {
        Usuario logado = usuarioLogado(req);
        return Response.of(200, service.atualizar(idDaRota(req), req.body(), logado).toMap());
    }

    public Response excluir(Request req) {
        Usuario logado = usuarioLogado(req);
        service.excluir(idDaRota(req), logado);
        return Response.vazia(204);
    }
}
