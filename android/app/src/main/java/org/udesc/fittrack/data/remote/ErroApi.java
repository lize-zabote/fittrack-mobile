package org.udesc.fittrack.data.remote;

import android.content.Context;

import org.udesc.fittrack.R;

import java.util.HashMap;
import java.util.Map;

public class ErroApi {

    public enum Tipo { SEM_CONEXAO, TEMPO_ESGOTADO, VALIDACAO, SESSAO, SERVIDOR, OUTRO }

    public final Tipo tipo;
    public final int status;
    public final String codigo;
    public final String mensagem;
    public final Map<String, String> campos;

    public ErroApi(Tipo tipo, int status, String codigo, String mensagem, Map<String, String> campos) {
        this.tipo = tipo;
        this.status = status;
        this.codigo = codigo;
        this.mensagem = mensagem;
        this.campos = campos == null ? new HashMap<>() : campos;
    }

    public boolean ehRede() {
        return tipo == Tipo.SEM_CONEXAO || tipo == Tipo.TEMPO_ESGOTADO;
    }

    public boolean tem(String codigoProcurado) {
        return codigoProcurado.equals(codigo);
    }

    public String texto(Context contexto) {
        switch (tipo) {
            case SEM_CONEXAO:
                return contexto.getString(R.string.erro_sem_conexao);
            case TEMPO_ESGOTADO:
                return contexto.getString(R.string.erro_tempo_esgotado);
            case SERVIDOR:
                return contexto.getString(R.string.erro_servidor);
            default:
                return mensagem != null && !mensagem.isEmpty() ? mensagem : contexto.getString(R.string.erro_generico);
        }
    }
}
