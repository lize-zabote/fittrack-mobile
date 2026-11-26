package org.udesc.fittrack.ui.publico;

import com.google.android.material.appbar.MaterialToolbar;
import org.udesc.fittrack.R;
import android.os.Bundle;

import androidx.annotation.Nullable;

import org.udesc.fittrack.ui.comum.BaseActivity;

public class TermosActivity extends BaseActivity {

    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_termos);
        toolbar = findViewById(R.id.toolbar);
        configurarToolbar(toolbar, true);
    }

    @Override
    protected boolean exigeSessao() {
        return false;
    }
}
