-- FitTrack: tabelas do banco (H2).
-- Enumeracoes sao VARCHAR com CHECK; o Hibernate nao altera o esquema.

CREATE TABLE usuario (
    id_usuario        INT AUTO_INCREMENT PRIMARY KEY,
    nome              VARCHAR(100) NOT NULL,
    email             VARCHAR(120) NOT NULL,
    senha_hash        VARCHAR(255) NOT NULL,
    consentimento_em  DATETIME NOT NULL,
    criado_em         DATETIME NOT NULL,
    CONSTRAINT uk_usuario_email UNIQUE (email)
);

CREATE TABLE modalidade (
    id_modalidade  INT AUTO_INCREMENT PRIMARY KEY,
    nome           VARCHAR(50) NOT NULL,
    categoria      VARCHAR(20) NOT NULL,
    met            DECIMAL(3,1) NOT NULL,
    CONSTRAINT uk_modalidade_nome UNIQUE (nome),
    CONSTRAINT ck_modalidade_categoria CHECK (categoria IN ('FORCA', 'AEROBICO', 'FLEXIBILIDADE', 'MISTO'))
);

CREATE TABLE exercicio (
    id_exercicio    INT AUTO_INCREMENT PRIMARY KEY,
    id_modalidade   INT NOT NULL,
    nome            VARCHAR(80) NOT NULL,
    grupo_muscular  VARCHAR(40) NULL,
    descricao       TEXT NULL,
    CONSTRAINT fk_exercicio_modalidade FOREIGN KEY (id_modalidade) REFERENCES modalidade (id_modalidade)
);

CREATE INDEX idx_exercicio_modalidade ON exercicio (id_modalidade);

CREATE TABLE treino (
    id_treino           INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario          INT NOT NULL,
    id_modalidade       INT NOT NULL,
    titulo              VARCHAR(100) NOT NULL,
    data_treino         DATE NOT NULL,
    duracao_min         SMALLINT NOT NULL,
    intensidade         VARCHAR(10) NOT NULL,
    status              VARCHAR(10) NOT NULL,
    observacoes         TEXT NULL,
    CONSTRAINT fk_treino_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_treino_modalidade FOREIGN KEY (id_modalidade) REFERENCES modalidade (id_modalidade),
    CONSTRAINT ck_treino_duracao CHECK (duracao_min > 0),
    CONSTRAINT ck_treino_intensidade CHECK (intensidade IN ('LEVE', 'MODERADA', 'VIGOROSA')),
    CONSTRAINT ck_treino_status CHECK (status IN ('PLANEJADO', 'REALIZADO'))
);

CREATE INDEX idx_treino_usuario_data ON treino (id_usuario, data_treino);

CREATE TABLE treino_exercicio (
    id_treino_exercicio  INT AUTO_INCREMENT PRIMARY KEY,
    id_treino            INT NOT NULL,
    id_exercicio         INT NOT NULL,
    ordem                TINYINT NOT NULL,
    series               TINYINT NULL,
    repeticoes           SMALLINT NULL,
    carga_kg             DECIMAL(6,2) NULL,
    distancia_km         DECIMAL(6,2) NULL,
    tempo_seg            INT NULL,
    CONSTRAINT fk_treino_exercicio_treino FOREIGN KEY (id_treino) REFERENCES treino (id_treino) ON DELETE CASCADE,
    CONSTRAINT fk_treino_exercicio_exercicio FOREIGN KEY (id_exercicio) REFERENCES exercicio (id_exercicio),
    CONSTRAINT uk_treino_exercicio_ordem UNIQUE (id_treino, ordem)
);

CREATE TABLE meta (
    id_meta        INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario     INT NOT NULL,
    titulo         VARCHAR(100) NOT NULL,
    tipo           VARCHAR(15) NOT NULL,
    valor_inicial  DECIMAL(8,2) NOT NULL,
    valor_alvo     DECIMAL(8,2) NOT NULL,
    unidade        VARCHAR(20) NOT NULL,
    data_inicio    DATE NOT NULL,
    data_limite    DATE NOT NULL,
    status         VARCHAR(10) NOT NULL,
    CONSTRAINT fk_meta_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT ck_meta_tipo CHECK (tipo IN ('PESO', 'FREQUENCIA', 'DISTANCIA', 'CARGA', 'TEMPO', 'PERSONALIZADA')),
    CONSTRAINT ck_meta_status CHECK (status IN ('ATIVA', 'CONCLUIDA', 'CANCELADA')),
    CONSTRAINT ck_meta_valores CHECK (valor_alvo <> valor_inicial),
    CONSTRAINT ck_meta_datas CHECK (data_limite >= data_inicio)
);

CREATE INDEX idx_meta_usuario ON meta (id_usuario, status);

CREATE TABLE progresso_meta (
    id_progresso   INT AUTO_INCREMENT PRIMARY KEY,
    id_meta        INT NOT NULL,
    data_registro  DATE NOT NULL,
    valor          DECIMAL(8,2) NOT NULL,
    observacao     VARCHAR(200) NULL,
    CONSTRAINT fk_progresso_meta FOREIGN KEY (id_meta) REFERENCES meta (id_meta) ON DELETE CASCADE
);

CREATE INDEX idx_progresso_meta ON progresso_meta (id_meta, data_registro);
