package org.udesc.fittrack.exception;

import java.time.OffsetDateTime;
import java.util.List;

public record ErroResposta(
        OffsetDateTime timestamp,
        int status,
        String codigo,
        String mensagem,
        String caminho,
        List<CampoErro> erros) { }
