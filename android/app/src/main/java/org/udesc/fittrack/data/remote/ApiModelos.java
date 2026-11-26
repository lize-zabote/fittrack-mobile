package org.udesc.fittrack.data.remote;

import java.time.LocalDate;
import java.util.List;

public final class ApiModelos {

    private ApiModelos() { }

    // erros
    public static class CampoErro {
        public String campo;
        public String mensagem;
    }

    public static class ErroResposta {
        public int status;
        public String codigo;
        public String mensagem;
        public List<CampoErro> erros;
    }

    // autenticação
    public static class UsuarioResposta {
        public Integer id;
        public String nome;
        public String email;
    }

    public static class AuthResposta {
        public String token;
        public String expiraEm;
        public UsuarioResposta usuario;
    }

    public static class CadastroRequest {
        public String nome;
        public String email;
        public String senha;
        public String confirmacaoSenha;
        public boolean aceiteTermos;
        public boolean consentimentoDadosSaude;
    }

    public static class LoginRequest {
        public String email;
        public String senha;

        public LoginRequest(String email, String senha) {
            this.email = email;
            this.senha = senha;
        }
    }

    // catálogo
    public static class Modalidade {
        public Integer id;
        public String nome;
    }

    public static class Exercicio {
        public Integer id;
        public String nome;
        public String grupoMuscular;
    }

    // treinos
    public static class ItemRequest {
        public Integer exercicioId;
        public Integer ordem;
        public Integer series;
        public Integer repeticoes;
        public Double cargaKg;
        public Double distanciaKm;
        public Integer tempoSeg;
    }

    public static class TreinoRequest {
        public String titulo;
        public LocalDate data;
        public Integer modalidadeId;
        public Integer duracaoMin;
        public String intensidade;
        public String observacoes;
        public List<ItemRequest> exercicios;
    }

    public static class ModalidadeResumo {
        public Integer id;
        public String nome;
    }

    public static class ExercicioResumo {
        public Integer id;
        public String nome;
    }

    public static class ItemResposta {
        public Integer ordem;
        public ExercicioResumo exercicio;
        public Integer series;
        public Integer repeticoes;
        public Double cargaKg;
        public Double distanciaKm;
        public Integer tempoSeg;
    }

    public static class TreinoResumo {
        public Integer id;
        public String titulo;
        public LocalDate data;
        public ModalidadeResumo modalidade;
        public Integer duracaoMin;
        public String intensidade;
        public String status;
    }

    public static class TreinoResposta extends TreinoResumo {
        public String observacoes;
        public List<ItemResposta> exercicios;
    }

    public static class SituacaoRequest {
        public String status;

        public SituacaoRequest(String status) {
            this.status = status;
        }
    }

    // metas
    public static class MetaRequest {
        public String titulo;
        public String tipo;
        public Double valorInicial;
        public Double valorAlvo;
        public String unidade;
        public LocalDate dataInicio;
        public LocalDate dataLimite;
    }

    public static class MetaResposta {
        public Integer id;
        public String titulo;
        public String tipo;
        public Double valorInicial;
        public Double valorAlvo;
        public String unidade;
        public LocalDate dataInicio;
        public LocalDate dataLimite;
        public String status;
        public Double valorAtual;
        public Double percentualConcluido;
        public boolean vencida;
    }

    public static class ProgressoRequest {
        public LocalDate data;
        public Double valor;
        public String observacao;
    }

    public static class ProgressoItem {
        public Integer id;
        public LocalDate data;
        public Double valor;
        public String observacao;
    }

    public static class ProgressoResposta {
        public Integer id;
        public MetaResposta meta;
    }

    // painel
    public static class PainelResposta {
        public int treinosNaSemana;
        public int minutosAtivos;
        public int metaOmsMinutos;
        public List<MetaResposta> metas;
        public List<TreinoResumo> ultimosTreinos;
        public List<TreinoResumo> proximosTreinos;
    }
}
