package org.udesc.fittrack.util;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import java.util.List;

public final class Opcoes<T> {

    private final AutoCompleteTextView campo;
    private final List<T> valores;
    private final List<String> rotulos;

    public Opcoes(Context contexto, AutoCompleteTextView campo, List<T> valores, List<String> rotulos) {
        this.campo = campo;
        this.valores = valores;
        this.rotulos = rotulos;
        campo.setAdapter(new ArrayAdapter<>(contexto, android.R.layout.simple_list_item_1, rotulos));
    }

    public T selecionado() {
        int i = rotulos.indexOf(campo.getText().toString());
        return i < 0 ? null : valores.get(i);
    }

    public void selecionar(T valor) {
        int i = valores.indexOf(valor);
        if (i >= 0) {
            campo.setText(rotulos.get(i), false);
        }
    }
}
