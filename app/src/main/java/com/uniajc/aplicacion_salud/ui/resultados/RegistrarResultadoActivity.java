package com.uniajc.aplicacion_salud.ui.resultados;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.db.PruebaSaludDao;
import com.uniajc.aplicacion_salud.data.db.ResultadoDao;
import com.uniajc.aplicacion_salud.data.model.PruebaSalud;
import com.uniajc.aplicacion_salud.data.model.Usuario;
import com.uniajc.aplicacion_salud.util.DateUtils;
import com.uniajc.aplicacion_salud.util.DialogHelper;
import com.uniajc.aplicacion_salud.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class RegistrarResultadoActivity extends AppCompatActivity {

    private AutoCompleteTextView actvPrueba;
    private TextInputEditText etValor;
    private TextInputEditText etFecha;

    private PruebaSaludDao pruebaDao;
    private ResultadoDao resultadoDao;

    private List<PruebaSalud> pruebas = new ArrayList<>();
    private PruebaSalud selectedPrueba = null;
    private String selectedFechaIso = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registrar_resultado);

        View header = findViewById(R.id.resultadosHeader);
        int headerTop = header.getPaddingTop();
        View root = findViewById(R.id.resultadosRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            header.setPadding(header.getPaddingLeft(), headerTop + bars.top,
                    header.getPaddingRight(), header.getPaddingBottom());
            v.setPadding(bars.left, 0, bars.right, bars.bottom);
            return insets;
        });

        pruebaDao = new PruebaSaludDao(this);
        resultadoDao = new ResultadoDao(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        actvPrueba = findViewById(R.id.actvResPrueba);
        etValor = findViewById(R.id.etResValor);
        etFecha = findViewById(R.id.etResFecha);
        TextInputLayout tilFecha = findViewById(R.id.tilResFecha);

        View.OnClickListener dateClickListener = v -> abrirCalendario();
        etFecha.setOnClickListener(dateClickListener);
        tilFecha.setEndIconOnClickListener(dateClickListener);

        findViewById(R.id.btnGuardarResultado).setOnClickListener(v -> guardarResultado());
        findViewById(R.id.btnLimpiarResultado).setOnClickListener(v -> {
            limpiarCampos();
            DialogHelper.showInfo(this, getString(R.string.res_msg_cleared));
        });

        cargarPruebasDropdown();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPruebasDropdown();
    }

    private void cargarPruebasDropdown() {
        pruebas = pruebaDao.listarTodas();
        List<String> labels = new ArrayList<>();
        for (PruebaSalud p : pruebas) {
            labels.add(p.toString());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                labels
        );
        actvPrueba.setAdapter(adapter);
        actvPrueba.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < pruebas.size()) {
                selectedPrueba = pruebas.get(position);
            }
        });

        if (pruebas.isEmpty()) {
            selectedPrueba = null;
            actvPrueba.setText("", false);
            DialogHelper.showWarning(this, getString(R.string.res_err_no_pruebas));
        }
    }

    private void abrirCalendario() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.res_date_picker_title)
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection != null) {
                selectedFechaIso = DateUtils.utcMillisToIso(selection);
                etFecha.setText(DateUtils.isoToDisplay(selectedFechaIso));
            }
        });

        picker.show(getSupportFragmentManager(), "VITALFLOW_DATE_PICKER");
    }

    private void guardarResultado() {
        if (pruebas.isEmpty()) {
            DialogHelper.showWarning(this, getString(R.string.res_err_no_pruebas));
            return;
        }
        if (selectedPrueba == null) {
            DialogHelper.showWarning(this, getString(R.string.res_err_select_prueba));
            return;
        }

        String valorTexto = etValor.getText() != null ? etValor.getText().toString().trim().replace(',', '.') : "";
        if (valorTexto.isEmpty()) {
            DialogHelper.showWarning(this, getString(R.string.res_err_empty_valor));
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(valorTexto);
        } catch (NumberFormatException e) {
            DialogHelper.showError(this, getString(R.string.res_err_invalid_valor));
            return;
        }

        if (selectedFechaIso.isEmpty()) {
            DialogHelper.showWarning(this, getString(R.string.res_err_empty_fecha));
            return;
        }

        Usuario user = SessionManager.getCurrentUser();
        String login = user != null ? user.getLogin() : "admin";

        if (resultadoDao.insertar(selectedPrueba.getCodigo(), login, valor, selectedFechaIso)) {
            String nombrePrueba = selectedPrueba.getNombre();
            String valorFmt = DateUtils.formatValue(valor);
            String fechaFmt = DateUtils.isoToDisplay(selectedFechaIso);
            limpiarCampos();
            DialogHelper.showSuccess(this, getString(R.string.res_msg_saved, nombrePrueba, valorFmt, fechaFmt));
        }
    }

    private void limpiarCampos() {
        selectedPrueba = null;
        selectedFechaIso = "";
        actvPrueba.setText("", false);
        etValor.setText("");
        etFecha.setText("");
    }
}
