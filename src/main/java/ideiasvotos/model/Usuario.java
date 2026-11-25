package ideiasvotos.model;

import ideiasvotos.core.Json;

import java.util.Map;

public class Usuario {
    public Long id;
    public String nome;
    public String senha;
    public String dataCadastro;

    public Usuario(Long id, String nome, String senha) {
        this(id, nome, senha, null);
    }

    public Usuario(Long id, String nome, String senha, String dataCadastro) {
        this.id = id;
        this.nome = nome;
        this.senha = senha;
        this.dataCadastro = dataCadastro;
    }

    public Map<String, Object> toMap() {
        return Json.obj("id", id, "nome", nome, "data_cadastro", dataCadastro);
    }
}
