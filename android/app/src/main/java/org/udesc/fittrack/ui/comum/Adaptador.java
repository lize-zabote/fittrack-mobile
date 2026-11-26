package org.udesc.fittrack.ui.comum;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public abstract class Adaptador<T> extends RecyclerView.Adapter<Adaptador.Linha> {

    public static class Linha extends RecyclerView.ViewHolder {
        Linha(View view) {
            super(view);
        }
    }

    private final int layoutLinha;
    private final List<T> itens = new ArrayList<>();

    protected Adaptador(int layoutLinha) {
        this.layoutLinha = layoutLinha;
    }

    protected abstract void preencher(View linha, T item);

    public void mostrar(List<T> novos) {
        itens.clear();
        itens.addAll(novos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Linha onCreateViewHolder(@NonNull ViewGroup pai, int tipo) {
        View view = LayoutInflater.from(pai.getContext()).inflate(layoutLinha, pai, false);
        return new Linha(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Linha linha, int posicao) {
        preencher(linha.itemView, itens.get(posicao));
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }
}
