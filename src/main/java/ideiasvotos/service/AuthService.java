package ideiasvotos.service;

import ideiasvotos.api.ApiException;
import ideiasvotos.dao.AuthApiDAO;

import java.util.Map;

public class AuthService {
    private final AuthApiDAO dao = new AuthApiDAO();

    public Map<String, Object> login(String nome, String senha) {
        return dao.login(nome, senha);
    }

    public Map<String, Object> cadastrarELogar(String nome, String senha, String confirmar) {
        if (!senha.equals(confirmar)) {
            throw new ApiException(422, "A confirmação de senha não confere");
        }
        dao.cadastrar(nome, senha);
        return dao.login(nome, senha);
    }

    public void logout(String jwt) {
        dao.logout(jwt);
    }
}
