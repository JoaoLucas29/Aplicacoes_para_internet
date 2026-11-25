package ideiasvotos.model;

import ideiasvotos.core.Json;

import java.util.Map;

public class Ideia {
    public Long id;
    public String titulo;
    public String descricao;
    public Long autorId;
    public String autorNome;
    public String dataCriacao;
    public long totalVotos;

    public Ideia(Long id, String titulo, String descricao, Long autorId) {
        this(id, titulo, descricao, autorId, null, null, 0);
    }

    public Ideia(Long id, String titulo, String descricao, Long autorId, String autorNome, String dataCriacao, long totalVotos) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.autorId = autorId;
        this.autorNome = autorNome;
        this.dataCriacao = dataCriacao;
        this.totalVotos = totalVotos;
    }

    public Map<String, Object> toMap() {
        return Json.obj(
                "id", id,
                "titulo", titulo,
                "descricao", descricao,
                "autor", Json.obj("id", autorId, "nome", autorNome),
                "total_votos", totalVotos,
                "data_criacao", dataCriacao);
    }
}
