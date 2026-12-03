package com.uniajc.aplicacion_salud.ui.pruebas;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.db.PruebaSaludDao;
import com.uniajc.aplicacion_salud.data.model.PruebaSalud;
import com.uniajc.aplicacion_salud.util.DialogHelper;

import java.util.List;
import java.util.Locale;

public class PruebasSaludActivity extends AppCompatActivity implements PruebasAdapter.OnPruebaActionListener {

    private TextInputEditText etCodigo;
    private TextInputEditText etNombre;
    private MaterialButton btnGuardar;
    private TextView tvListTitle;
    private View cardEmpty;
    private RecyclerView rvPruebas;

    private PruebaSaludDao pruebaDao;
    private PruebasAdapter adapter;
    private String editingCodigo = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pruebas_salud);

        View header = findViewById(R.id.pruebasHeader);
        int headerTop = header.getPaddingTop();
        View root = findViewById(R.id.pruebasRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            header.setPadding(header.getPaddingLeft(), headerTop + bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });

        pruebaDao = new PruebaSaludDao(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        etCodigo = findViewById(R.id.etPruebaCodigo);
        etNombre = findViewById(R.id.etPruebaNombre);
        btnGuardar = findViewById(R.id.btnGuardarPrueba);
        tvListTitle = findViewById(R.id.tvPruebasListTitle);
        cardEmpty = findViewById(R.id.cardPruebasEmpty);
        rvPruebas = findViewById(R.id.rvPruebas);

        rvPruebas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PruebasAdapter(this);
        rvPruebas.setAdapter(adapter);

        btnGuardar.setOnClickListener(v -> guardarPrueba());
        findViewById(R.id.btnLimpiarPrueba).setOnClickListener(v -> limpiarFormulario());

        cargarPruebas();
    }

    private void guardarPrueba() {
        String codigo = etCodigo.getText() != null ? etCodigo.getText().toString().trim().toUpperCase(Locale.ROOT) : "";
        String nombre = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";

        if (codigo.isEmpty() || nombre.isEmpty()) {
            DialogHelper.showWarning(this, getString(R.string.pruebas_err_empty));
            return;
        }

        if (editingCodigo == null) {
            if (pruebaDao.existeCodigo(codigo)) {
                DialogHelper.showError(this, getString(R.string.pruebas_err_duplicate, codigo));
                return;
            }
            if (pruebaDao.insertar(codigo, nombre)) {
                DialogHelper.showSuccess(this, getString(R.string.pruebas_msg_created, nombre));
                limpiarFormulario();
                cargarPruebas();
            }
        } else {
            if (pruebaDao.actualizar(editingCodigo, nombre)) {
                DialogHelper.showSuccess(this, getString(R.string.pruebas_msg_updated, nombre));
                limpiarFormulario();
                cargarPruebas();
            }
        }
    }

    private void limpiarFormulario() {
        editingCodigo = null;
        etCodigo.setEnabled(true);
        etCodigo.setText("");
        etNombre.setText("");
        btnGuardar.setText(R.string.pruebas_btn_save);
    }

    private void cargarPruebas() {
        List<PruebaSalud> lista = pruebaDao.listarTodas();
        adapter.setItems(lista);
        tvListTitle.setText(getString(R.string.pruebas_list_title, lista.size()));

        if (lista.isEmpty()) {
            cardEmpty.setVisibility(View.VISIBLE);
            rvPruebas.setVisibility(View.GONE);
        } else {
            cardEmpty.setVisibility(View.GONE);
            rvPruebas.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onEdit(PruebaSalud prueba) {
        editingCodigo = prueba.getCodigo();
        etCodigo.setText(prueba.getCodigo());
        etCodigo.setEnabled(false);
        etNombre.setText(prueba.getNombre());
        btnGuardar.setText(R.string.pruebas_btn_update);
    }

    @Override
    public void onDelete(PruebaSalud prueba) {
        DialogHelper.showConfirm(
                this,
                getString(R.string.pruebas_delete_title),
                getString(R.string.pruebas_delete_msg, prueba.getNombre(), prueba.getCodigo()),
                () -> {
                    if (pruebaDao.eliminar(prueba.getCodigo())) {
                        if (prueba.getCodigo().equals(editingCodigo)) {
                            limpiarFormulario();
                        }
                        DialogHelper.showSuccess(this, getString(R.string.pruebas_msg_deleted));
                        cargarPruebas();
                    }
                }
        );
    }
}
