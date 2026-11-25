CREATE DATABASE IF NOT EXISTS ideias_votos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ideias_votos;

CREATE TABLE usuario (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nome          VARCHAR(100) NOT NULL,
    senha         VARCHAR(255) NOT NULL,            
    data_cadastro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_usuario_nome (nome)
) ENGINE=InnoDB;

CREATE TABLE ideia (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    titulo       VARCHAR(150) NOT NULL,
    descricao    TEXT NOT NULL,
    usuario_id   INT NOT NULL,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    KEY idx_ideia_usuario (usuario_id),
    KEY idx_ideia_data (data_criacao),
    CONSTRAINT fk_ideia_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE voto (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    ideia_id   INT NOT NULL,
    usuario_id INT NOT NULL,
    data_voto  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_voto_unico (ideia_id, usuario_id),   
    KEY idx_voto_usuario (usuario_id),
    CONSTRAINT fk_voto_ideia   FOREIGN KEY (ideia_id)   REFERENCES ideia(id)   ON DELETE CASCADE,
    CONSTRAINT fk_voto_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE comentario (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    texto           TEXT NOT NULL,
    ideia_id        INT NOT NULL,
    usuario_id      INT NOT NULL,
    data_comentario TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    KEY idx_comentario_ideia (ideia_id, data_comentario),
    KEY idx_comentario_usuario (usuario_id),
    CONSTRAINT fk_comentario_ideia   FOREIGN KEY (ideia_id)   REFERENCES ideia(id)   ON DELETE CASCADE,
    CONSTRAINT fk_comentario_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE token_revogado (
    jti       CHAR(32) PRIMARY KEY,
    expira_em DATETIME NOT NULL,
    KEY idx_token_expira (expira_em)
) ENGINE=InnoDB;
