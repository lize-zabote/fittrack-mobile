package org.udesc.fittrack.data.remote;

public class Resultado<T> {

    public final T dados;
    public final ErroApi erro;

    private Resultado(T dados, ErroApi erro) {
        this.dados = dados;
        this.erro = erro;
    }

    public static <T> Resultado<T> sucesso(T dados) {
        return new Resultado<>(dados, null);
    }

    public static <T> Resultado<T> falha(ErroApi erro) {
        return new Resultado<>(null, erro);
    }

    public boolean ok() {
        return erro == null;
    }
}
