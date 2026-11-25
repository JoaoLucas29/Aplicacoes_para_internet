package ideiasvotos.controller;

import ideiasvotos.core.Request;
import ideiasvotos.core.Response;
import ideiasvotos.model.Ideia;
import ideiasvotos.model.Usuario;
import ideiasvotos.service.IdeiaService;
import ideiasvotos.service.UsuarioService;

import java.util.List;
import java.util.Map;

public class IdeiaController extends BaseController {
    private final IdeiaService service;

    public IdeiaController(IdeiaService service, UsuarioService usuarios) {
        super(usuarios);
        this.service = service;
    }

    public Response listar(Request req) {
        List<Map<String, Object>> lista = service.listar(req.query.get("ordem"), req.query.get("usuario_id"))
                .stream().map(Ideia::toMap).toList();
        return Response.of(200, lista);
    }

    public Response buscar(Request req) {
        return Response.of(200, service.buscarPorId(idDaRota(req)).toMap());
    }

    public Response criar(Request req) {
        Usuario autor = usuarioLogado(req);
        return Response.of(201, service.criar(autor, req.body()).toMap());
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
