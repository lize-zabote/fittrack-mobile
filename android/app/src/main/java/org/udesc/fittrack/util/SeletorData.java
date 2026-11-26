package org.udesc.fittrack.util;

import androidx.fragment.app.FragmentManager;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputLayout;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.function.Consumer;

public final class SeletorData {

    private SeletorData() { }

    public static void abrir(FragmentManager fm, LocalDate inicial, Consumer<LocalDate> aoEscolher) {
        LocalDate base = inicial != null ? inicial : LocalDate.now();
        MaterialDatePicker<Long> seletor = MaterialDatePicker.Builder.datePicker()
                .setSelection(base.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                .build();
        seletor.addOnPositiveButtonClickListener(ms ->
                aoEscolher.accept(Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate()));
        seletor.show(fm, "data");
    }

    public static void ligar(TextInputLayout campo, FragmentManager fm) {
        android.view.View.OnClickListener abrir = v -> abrir(fm, Formatos.lerData(Campos.texto(campo)), data -> {
            Campos.definir(campo, Formatos.data(data));
            campo.setError(null);
        });
        campo.getEditText().setOnClickListener(abrir);
        campo.setEndIconOnClickListener(abrir);
    }
}
