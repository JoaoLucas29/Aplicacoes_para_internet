package ideiasvotos.model;

import ideiasvotos.core.Json;

import java.util.Map;

public class Comentario {
    public Long id;
    public String texto;
    public Long ideiaId;
    public Long autorId;
    public String autorNome;
    public String dataComentario;

    public Comentario(Long id, String texto, Long ideiaId, Long autorId) {
        this(id, texto, ideiaId, autorId, null, null);
    }

    public Comentario(Long id, String texto, Long ideiaId, Long autorId, String autorNome, String dataComentario) {
        this.id = id;
        this.texto = texto;
        this.ideiaId = ideiaId;
        this.autorId = autorId;
        this.autorNome = autorNome;
        this.dataComentario = dataComentario;
    }

    public Map<String, Object> toMap() {
        return Json.obj(
                "id", id,
                "texto", texto,
                "ideia_id", ideiaId,
                "autor", Json.obj("id", autorId, "nome", autorNome),
                "data_comentario", dataComentario);
    }
}
