package org.udesc.fittrack.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

import org.udesc.fittrack.data.remote.Chamada;
import org.udesc.fittrack.data.remote.ApiModelos.AuthResposta;
import org.udesc.fittrack.data.remote.ApiModelos.UsuarioResposta;

import java.time.OffsetDateTime;

public final class Sessao {

    private static final String ARQUIVO = "fittrack_sessao";
    private static final String TOKEN = "token";
    private static final String EXPIRA_EM = "expira_em";
    private static final String USUARIO = "usuario";

    private static final Gson GSON = Chamada.GSON;

    private static Runnable aoExpirar;

    private static SharedPreferences prefs;
    private static UsuarioResposta usuarioEmMemoria;

    private Sessao() { }

    public static void iniciar(Context contexto) {
        prefs = contexto.getApplicationContext().getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    public static synchronized void salvar(AuthResposta auth) {
        long expiraMs = 0;
        try {
            expiraMs = OffsetDateTime.parse(auth.expiraEm).toInstant().toEpochMilli();
        } catch (RuntimeException ignorado) {
        }
        usuarioEmMemoria = auth.usuario;
        prefs.edit()
                .putString(TOKEN, auth.token)
                .putLong(EXPIRA_EM, expiraMs)
                .putString(USUARIO, GSON.toJson(auth.usuario))
                .apply();
    }

    public static synchronized String token() {
        return prefs == null ? null : prefs.getString(TOKEN, null);
    }

    public static synchronized boolean estaAutenticado() {
        long expira = prefs.getLong(EXPIRA_EM, 0);
        return token() != null && (expira == 0 || expira > System.currentTimeMillis());
    }

    public static synchronized UsuarioResposta usuario() {
        if (usuarioEmMemoria == null) {
            String json = prefs.getString(USUARIO, null);
            usuarioEmMemoria = json == null ? null : GSON.fromJson(json, UsuarioResposta.class);
        }
        return usuarioEmMemoria;
    }

    public static synchronized void encerrar() {
        usuarioEmMemoria = null;
        prefs.edit().clear().apply();
    }

    public static void expirar() {
        encerrar();
        if (aoExpirar != null) {
            aoExpirar.run();
        }
    }

    public static void quandoExpirar(Runnable acao) {
        aoExpirar = acao;
    }
}
