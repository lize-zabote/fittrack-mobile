package org.udesc.fittrack.data.remote;

import com.google.gson.reflect.TypeToken;

import org.udesc.fittrack.data.local.Sessao;
import org.udesc.fittrack.data.remote.ApiModelos.*;
import org.udesc.fittrack.data.remote.Chamada.Retorno;

import java.util.List;

public final class FitTrackApi {

    private FitTrackApi() { }

    // autenticação
    public static void login(String email, String senha, Retorno<AuthResposta> r) {
        Chamada.post("auth/login", new LoginRequest(email, senha), AuthResposta.class, guardarSessao(r));
    }

    public static void cadastro(CadastroRequest corpo, Retorno<AuthResposta> r) {
        Chamada.post("auth/cadastro", corpo, AuthResposta.class, guardarSessao(r));
    }

    private static Retorno<AuthResposta> guardarSessao(Retorno<AuthResposta> r) {
        return resultado -> {
            if (resultado.ok()) {
                Sessao.salvar(resultado.dados);
            }
            r.aoConcluir(resultado);
        };
    }

    // catálogo
    public static void modalidades(Retorno<List<Modalidade>> r) {
        Chamada.get("modalidades", new TypeToken<List<Modalidade>>() { }.getType(), r);
    }

    public static void exercicios(int idModalidade, Retorno<List<Exercicio>> r) {
        Chamada.get("modalidades/" + idModalidade + "/exercicios", new TypeToken<List<Exercicio>>() { }.getType(), r);
    }

    // treinos
    public static void treinos(String status, Retorno<List<TreinoResumo>> r) {
        String caminho = status == null ? "treinos" : "treinos?status=" + status;
        Chamada.get(caminho, new TypeToken<List<TreinoResumo>>() { }.getType(), r);
    }

    public static void treino(int id, Retorno<TreinoResposta> r) {
        Chamada.get("treinos/" + id, TreinoResposta.class, r);
    }

    public static void salvarTreino(Integer id, TreinoRequest corpo, Retorno<TreinoResposta> r) {
        if (id == null) {
            Chamada.post("treinos", corpo, TreinoResposta.class, r);
        } else {
            Chamada.put("treinos/" + id, corpo, TreinoResposta.class, r);
        }
    }

    public static void excluirTreino(int id, Retorno<Void> r) {
        Chamada.delete("treinos/" + id, null, r);
    }

    public static void marcarRealizado(int id, Retorno<TreinoResposta> r) {
        Chamada.patch("treinos/" + id + "/situacao", new SituacaoRequest("REALIZADO"), TreinoResposta.class, r);
    }

    // metas
    public static void metas(String status, Retorno<List<MetaResposta>> r) {
        String caminho = status == null ? "metas" : "metas?status=" + status;
        Chamada.get(caminho, new TypeToken<List<MetaResposta>>() { }.getType(), r);
    }

    public static void meta(int id, Retorno<MetaResposta> r) {
        Chamada.get("metas/" + id, MetaResposta.class, r);
    }

    public static void salvarMeta(Integer id, MetaRequest corpo, Retorno<MetaResposta> r) {
        if (id == null) {
            Chamada.post("metas", corpo, MetaResposta.class, r);
        } else {
            Chamada.put("metas/" + id, corpo, MetaResposta.class, r);
        }
    }

    public static void excluirMeta(int id, Retorno<Void> r) {
        Chamada.delete("metas/" + id, null, r);
    }

    public static void cancelarMeta(int id, Retorno<MetaResposta> r) {
        Chamada.patch("metas/" + id + "/situacao", new SituacaoRequest("CANCELADA"), MetaResposta.class, r);
    }

    public static void progressos(int id, Retorno<List<ProgressoItem>> r) {
        Chamada.get("metas/" + id + "/progresso", new TypeToken<List<ProgressoItem>>() { }.getType(), r);
    }

    public static void registrarProgresso(int id, ProgressoRequest corpo, Retorno<ProgressoResposta> r) {
        Chamada.post("metas/" + id + "/progresso", corpo, ProgressoResposta.class, r);
    }

    // painel
    public static void painel(Retorno<PainelResposta> r) {
        Chamada.get("painel", PainelResposta.class, r);
    }
}
