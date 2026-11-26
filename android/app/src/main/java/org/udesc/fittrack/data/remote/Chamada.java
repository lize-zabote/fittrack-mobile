package org.udesc.fittrack.data.remote;

import android.os.Handler;
import android.os.Looper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import org.udesc.fittrack.BuildConfig;
import org.udesc.fittrack.data.local.Sessao;
import org.udesc.fittrack.data.remote.ApiModelos.CampoErro;
import org.udesc.fittrack.data.remote.ApiModelos.ErroResposta;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.SocketTimeoutException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public final class Chamada {

    public interface Retorno<T> {
        void aoConcluir(Resultado<T> resultado);
    }

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class,
                    (JsonDeserializer<LocalDate>) (json, tipo, ctx) -> LocalDate.parse(json.getAsString()))
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (data, tipo, ctx) -> new JsonPrimitive(data.toString()))
            .create();

    private static final OkHttpClient cliente = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build();

    private static final ExecutorService executor = Executors.newFixedThreadPool(4);

    private Chamada() { }

    public static <T> void get(String caminho, Type tipo, Retorno<T> retorno) {
        executar("GET", caminho, null, tipo, retorno);
    }

    public static <T> void post(String caminho, Object corpo, Type tipo, Retorno<T> retorno) {
        executar("POST", caminho, corpo, tipo, retorno);
    }

    public static <T> void put(String caminho, Object corpo, Type tipo, Retorno<T> retorno) {
        executar("PUT", caminho, corpo, tipo, retorno);
    }

    public static <T> void patch(String caminho, Object corpo, Type tipo, Retorno<T> retorno) {
        executar("PATCH", caminho, corpo, tipo, retorno);
    }

    public static <T> void delete(String caminho, Object corpo, Retorno<T> retorno) {
        executar("DELETE", caminho, corpo, Void.class, retorno);
    }

    private static <T> void executar(String metodo, String caminho, Object corpo, Type tipo, Retorno<T> retorno) {
        Handler threadPrincipal = new Handler(Looper.getMainLooper());
        String token = Sessao.token();
        Request.Builder pedido = new Request.Builder()
                .url(BuildConfig.API_BASE_URL + caminho)
                .header("Accept", "application/json");
        if (token != null) {
            pedido.header("Authorization", "Bearer " + token);
        }
        RequestBody conteudo = null;
        if (corpo != null) {
            conteudo = RequestBody.create(GSON.toJson(corpo), JSON);
        } else if (!metodo.equals("GET") && !metodo.equals("DELETE")) {
            conteudo = RequestBody.create("", JSON);
        }
        pedido.method(metodo, conteudo);

        executor.execute(() -> {
            Resultado<T> resultado;
            try (Response resposta = cliente.newCall(pedido.build()).execute()) {
                String texto = resposta.body() == null ? "" : resposta.body().string();
                if (resposta.isSuccessful()) {
                    T dados = (tipo == Void.class || texto.isEmpty()) ? null : GSON.fromJson(texto, tipo);
                    resultado = Resultado.sucesso(dados);
                } else {
                    if (resposta.code() == 401 && token != null) {
                        threadPrincipal.post(Sessao::expirar); // token vencido ou inválido
                    }
                    resultado = Resultado.falha(converterErro(resposta.code(), texto));
                }
            } catch (SocketTimeoutException e) {
                resultado = Resultado.falha(new ErroApi(ErroApi.Tipo.TEMPO_ESGOTADO, 0, null, null, null));
            } catch (IOException e) {
                resultado = Resultado.falha(new ErroApi(ErroApi.Tipo.SEM_CONEXAO, 0, null, null, null));
            } catch (RuntimeException e) {
                resultado = Resultado.falha(new ErroApi(ErroApi.Tipo.OUTRO, 0, null, e.getMessage(), null));
            }
            Resultado<T> fim = resultado;
            threadPrincipal.post(() -> retorno.aoConcluir(fim));
        });
    }

    private static ErroApi converterErro(int status, String corpo) {
        String codigo = null;
        String mensagem = null;
        Map<String, String> campos = new HashMap<>();
        try {
            ErroResposta erro = GSON.fromJson(corpo, ErroResposta.class);
            if (erro != null) {
                codigo = erro.codigo;
                mensagem = erro.mensagem;
                if (erro.erros != null) {
                    for (CampoErro c : erro.erros) {
                        campos.putIfAbsent(c.campo, c.mensagem);
                    }
                }
            }
        } catch (RuntimeException ignorado) {
            // corpo fora do formato: fica só o status
        }
        ErroApi.Tipo tipo;
        if (status == 401) {
            tipo = ErroApi.Tipo.SESSAO;
        } else if (status >= 500) {
            tipo = ErroApi.Tipo.SERVIDOR;
        } else if (status == 400) {
            tipo = ErroApi.Tipo.VALIDACAO;
        } else {
            tipo = ErroApi.Tipo.OUTRO;
        }
        return new ErroApi(tipo, status, codigo, mensagem, campos);
    }
}
