package com.uniajc.aplicacion_salud.ui.reporte;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.db.PruebaSaludDao;
import com.uniajc.aplicacion_salud.data.db.ResultadoDao;
import com.uniajc.aplicacion_salud.data.model.PruebaSalud;
import com.uniajc.aplicacion_salud.data.model.ResultadoPrueba;
import com.uniajc.aplicacion_salud.util.DateUtils;
import com.uniajc.aplicacion_salud.util.DialogHelper;

import java.util.ArrayList;
import java.util.List;

public class ReporteActivity extends AppCompatActivity implements ReporteAdapter.OnResultadoDeleteListener {

    private AutoCompleteTextView actvFiltro;
    private TextView tvCount;
    private View cardEmpty;
    private RecyclerView rvReporte;

    private PruebaSaludDao pruebaDao;
    private ResultadoDao resultadoDao;
    private ReporteAdapter adapter;

    private List<PruebaSalud> pruebas = new ArrayList<>();
    private String selectedCodigoFiltro = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reporte);

        View header = findViewById(R.id.reporteHeader);
        int headerTop = header.getPaddingTop();
        View root = findViewById(R.id.reporteRoot);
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

        actvFiltro = findViewById(R.id.actvReporteFiltro);
        tvCount = findViewById(R.id.tvReporteCount);
        cardEmpty = findViewById(R.id.cardReporteEmpty);
        rvReporte = findViewById(R.id.rvReporte);

        rvReporte.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReporteAdapter(this);
        rvReporte.setAdapter(adapter);

        configurarFiltro();
        cargarResultados();
    }

    private void configurarFiltro() {
        pruebas = pruebaDao.listarTodas();
        List<String> opciones = new ArrayList<>();
        opciones.add(getString(R.string.rep_filter_all));
        for (PruebaSalud p : pruebas) {
            opciones.add(p.toString());
        }

        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                opciones
        );
        actvFiltro.setAdapter(filterAdapter);
        actvFiltro.setText(getString(R.string.rep_filter_all), false);
        actvFiltro.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                selectedCodigoFiltro = null;
            } else if (position - 1 < pruebas.size()) {
                selectedCodigoFiltro = pruebas.get(position - 1).getCodigo();
            }
            cargarResultados();
        });
    }

    private void cargarResultados() {
        List<ResultadoPrueba> resultados = resultadoDao.listarOrdenadoDesc(selectedCodigoFiltro);
        adapter.setItems(resultados);
        tvCount.setText(getString(R.string.rep_total_count, resultados.size()));

        if (resultados.isEmpty()) {
            cardEmpty.setVisibility(View.VISIBLE);
            rvReporte.setVisibility(View.GONE);
        } else {
            cardEmpty.setVisibility(View.GONE);
            rvReporte.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDelete(ResultadoPrueba resultado) {
        String valorFmt = DateUtils.formatValue(resultado.getValor());
        String fechaFmt = DateUtils.isoToDisplay(resultado.getFechaIso());
        DialogHelper.showConfirm(
                this,
                getString(R.string.rep_delete_title),
                getString(R.string.rep_delete_msg, valorFmt, resultado.getNombrePrueba(), fechaFmt),
                () -> {
                    if (resultadoDao.eliminar(resultado.getId())) {
                        DialogHelper.showSuccess(this, getString(R.string.rep_msg_deleted));
                        cargarResultados();
                    }
                }
        );
    }
}
