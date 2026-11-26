package org.udesc.fittrack.ui.principal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.remote.Chamada.Retorno;
import org.udesc.fittrack.ui.comum.Adaptador;
import org.udesc.fittrack.ui.comum.Mensagens;

import java.util.List;

public abstract class FragmentoLista<T> extends Fragment {

    protected View raiz;
    protected ChipGroup filtros;
    protected SwipeRefreshLayout atualizar;
    protected RecyclerView lista;
    protected TextView vazio;
    protected ExtendedFloatingActionButton botaoAdicionar;

    protected abstract void buscar(Retorno<List<T>> retorno);

    protected abstract Adaptador<T> adaptador();

    protected abstract int textoVazio();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        raiz = inflater.inflate(R.layout.fragment_lista, container, false);
        filtros = raiz.findViewById(R.id.filtros);
        atualizar = raiz.findViewById(R.id.atualizar);
        lista = raiz.findViewById(R.id.lista);
        vazio = raiz.findViewById(R.id.vazio);
        botaoAdicionar = raiz.findViewById(R.id.botaoAdicionar);
        return raiz;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        lista.setLayoutManager(new LinearLayoutManager(requireContext()));
        lista.setAdapter(adaptador());
        atualizar.setOnRefreshListener(this::recarregar);
        vazio.setText(textoVazio());
    }

    public void recarregar() {
        atualizar.setRefreshing(true);
        buscar(resultado -> {
            if (!isAdded() || raiz == null) {
                return; // a tela já foi fechada
            }
            atualizar.setRefreshing(false);
            if (!resultado.ok()) {
                Mensagens.erro(raiz, resultado.erro, this::recarregar);
                return;
            }
            adaptador().mostrar(resultado.dados);
            vazio.setVisibility(resultado.dados.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    protected void adicionarChip(int rotulo, boolean marcado, Runnable aoSelecionar) {
        Chip chip = new Chip(requireContext(), null, com.google.android.material.R.attr.chipStyle);
        chip.setText(rotulo);
        chip.setCheckable(true);
        chip.setId(View.generateViewId());
        filtros.addView(chip);
        chip.setChecked(marcado);
        chip.setOnClickListener(v -> aoSelecionar.run());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        raiz = null;
    }
}
