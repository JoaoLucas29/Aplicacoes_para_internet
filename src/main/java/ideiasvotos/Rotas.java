package ideiasvotos;

import ideiasvotos.controller.ComentarioController;
import ideiasvotos.controller.HealthController;
import ideiasvotos.controller.IdeiaController;
import ideiasvotos.controller.UsuarioController;
import ideiasvotos.controller.VotoController;
import ideiasvotos.core.Router;
import ideiasvotos.dao.ComentarioDAO;
import ideiasvotos.dao.HealthDAO;
import ideiasvotos.dao.IdeiaDAO;
import ideiasvotos.dao.TokenRevogadoDAO;
import ideiasvotos.dao.UsuarioDAO;
import ideiasvotos.dao.VotoDAO;
import ideiasvotos.service.ComentarioService;
import ideiasvotos.service.HealthService;
import ideiasvotos.service.IdeiaService;
import ideiasvotos.service.UsuarioService;
import ideiasvotos.service.VotoService;

public final class Rotas {
    private Rotas() {}

    public static Router montar(UsuarioDAO usuarioDao, IdeiaDAO ideiaDao, VotoDAO votoDao, ComentarioDAO comentarioDao,
                                TokenRevogadoDAO tokenDao, HealthDAO healthDao) {
        UsuarioService usuarios = new UsuarioService(usuarioDao, tokenDao);
        IdeiaService ideias = new IdeiaService(ideiaDao);
        VotoService votos = new VotoService(votoDao, ideias);
        ComentarioService comentarios = new ComentarioService(comentarioDao, ideias);

        UsuarioController uc = new UsuarioController(usuarios);
        IdeiaController ic = new IdeiaController(ideias, usuarios);
        VotoController vc = new VotoController(votos, usuarios);
        ComentarioController cc = new ComentarioController(comentarios, usuarios);
        HealthController hc = new HealthController(new HealthService(healthDao), usuarios);

        Router r = new Router();

        r.add("GET", "/api/health", hc::status);

        // ---- Autenticação / Usuários
        r.add("POST",   "/api/usuarios",      uc::cadastrar);
        r.add("POST",   "/api/login",         uc::login);
        r.add("POST",   "/api/logout",        uc::logout);
        r.add("GET",    "/api/usuarios/me",   uc::perfil);
        r.add("PUT",    "/api/usuarios/me",   uc::atualizar);
        r.add("PATCH",  "/api/usuarios/me",   uc::atualizar);
        r.add("DELETE", "/api/usuarios/me",   uc::excluir);
        r.add("GET",    "/api/usuarios",      uc::listar);
        r.add("GET",    "/api/usuarios/{id}", uc::buscar);

        // ---- Ideias
        r.add("GET",    "/api/ideias",        ic::listar);
        r.add("POST",   "/api/ideias",        ic::criar);
        r.add("GET",    "/api/ideias/{id}",   ic::buscar);
        r.add("PUT",    "/api/ideias/{id}",   ic::atualizar);
        r.add("DELETE", "/api/ideias/{id}",   ic::excluir);

        // ---- Votos
        r.add("POST",   "/api/ideias/{id}/votos", vc::votar);
        r.add("DELETE", "/api/ideias/{id}/votos", vc::removerVoto);

        // ---- Comentários
        r.add("GET",    "/api/ideias/{id}/comentarios", cc::listarPorIdeia);
        r.add("POST",   "/api/ideias/{id}/comentarios", cc::criar);
        r.add("GET",    "/api/comentarios/{id}",        cc::buscar);
        r.add("PUT",    "/api/comentarios/{id}",        cc::atualizar);
        r.add("DELETE", "/api/comentarios/{id}",        cc::excluir);

        return r;
    }

    public static Router montar() {
        return montar(new UsuarioDAO(), new IdeiaDAO(), new VotoDAO(), new ComentarioDAO(), new TokenRevogadoDAO(), new HealthDAO());
    }
}
