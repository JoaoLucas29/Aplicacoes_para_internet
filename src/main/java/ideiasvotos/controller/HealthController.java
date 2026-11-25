package ideiasvotos.controller;

import ideiasvotos.core.Request;
import ideiasvotos.core.Response;
import ideiasvotos.service.HealthService;
import ideiasvotos.service.UsuarioService;

public class HealthController extends BaseController {
    private final HealthService service;

    public HealthController(HealthService service, UsuarioService usuarios) {
        super(usuarios);
        this.service = service;
    }

    public Response status(Request req) {
        var r = service.status();
        return Response.of("ok".equals(r.get("status")) ? 200 : 503, r);
    }
}
