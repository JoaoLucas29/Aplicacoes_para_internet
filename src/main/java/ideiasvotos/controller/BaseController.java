package ideiasvotos.controller;

import ideiasvotos.core.HttpException;
import ideiasvotos.core.Request;
import ideiasvotos.core.Texto;
import ideiasvotos.model.Usuario;
import ideiasvotos.service.UsuarioService;

public abstract class BaseController {
    private final UsuarioService autenticador;

    protected BaseController(UsuarioService autenticador) {
        this.autenticador = autenticador;
    }

    protected Usuario usuarioLogado(Request req) {
        return autenticador.autenticar(req.bearerToken());
    }

    protected long idDaRota(Request req) {
        String v = req.params.getOrDefault("id", "");
        if (!Texto.soDigitos(v)) {
            throw HttpException.badRequest("Parâmetro 'id' inválido");
        }
        long id;
        try {
            id = Long.parseLong(v);
        } catch (NumberFormatException e) {
            id = Long.MAX_VALUE;
        }
        if (id < 1) {
            throw HttpException.badRequest("Parâmetro 'id' inválido");
        }
        return id;
    }
}
