package org.udesc.fittrack.exception;

import org.springframework.http.HttpStatus;

import java.util.List;

public class NegocioException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;
    private final List<CampoErro> erros;

    public NegocioException(HttpStatus status, String codigo, String mensagem) {
        this(status, codigo, mensagem, List.of());
    }

    public NegocioException(HttpStatus status, String codigo, String mensagem, List<CampoErro> erros) {
        super(mensagem);
        this.status = status;
        this.codigo = codigo;
        this.erros = erros;
    }

    public static NegocioException validacao(String campo, String mensagem) {
        return new NegocioException(HttpStatus.BAD_REQUEST, "VALIDACAO", "Dados inválidos.",
                List.of(new CampoErro(campo, mensagem)));
    }

    public static NegocioException naoEncontrado(String mensagem) {
        return new NegocioException(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", mensagem);
    }

    public static NegocioException acessoNegado(String mensagem) {
        return new NegocioException(HttpStatus.FORBIDDEN, "ACESSO_NEGADO", mensagem);
    }

    public HttpStatus getStatus() { return status; }
    public String getCodigo() { return codigo; }
    public List<CampoErro> getErros() { return erros; }
}
