package com.uniajc.aplicacion_salud.ui.grafico;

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

import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.db.PruebaSaludDao;
import com.uniajc.aplicacion_salud.data.db.ResultadoDao;
import com.uniajc.aplicacion_salud.data.model.PruebaSalud;
import com.uniajc.aplicacion_salud.data.model.ResultadoPrueba;
import com.uniajc.aplicacion_salud.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class GraficoActivity extends AppCompatActivity {

    private AutoCompleteTextView actvPrueba;
    private View cardEmpty;
    private TextView tvEmptyMsg;
    private View chartContentGroup;
    private TextView tvStatLatest;
    private TextView tvStatMin;
    private TextView tvStatMax;
    private TextView tvStatAvg;
    private TextView tvChartTitle;
    private TextView tvSelectedPointInfo;
    private TextView tvTrendSummary;
    private SaludLineChartView chartView;

    private PruebaSaludDao pruebaDao;
    private ResultadoDao resultadoDao;
    private List<PruebaSalud> pruebas = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_grafico);

        View header = findViewById(R.id.graficoHeader);
        int headerTop = header.getPaddingTop();
        View root = findViewById(R.id.graficoRoot);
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

        actvPrueba = findViewById(R.id.actvGraficoPrueba);
        cardEmpty = findViewById(R.id.cardGraficoEmpty);
        tvEmptyMsg = findViewById(R.id.tvGraficoEmptyMsg);
        chartContentGroup = findViewById(R.id.chartContentGroup);
        tvStatLatest = findViewById(R.id.tvStatLatest);
        tvStatMin = findViewById(R.id.tvStatMin);
        tvStatMax = findViewById(R.id.tvStatMax);
        tvStatAvg = findViewById(R.id.tvStatAvg);
        tvChartTitle = findViewById(R.id.tvChartTitle);
        tvSelectedPointInfo = findViewById(R.id.tvSelectedPointInfo);
        tvTrendSummary = findViewById(R.id.tvTrendSummary);
        chartView = findViewById(R.id.saludLineChart);

        chartView.setOnPointSelectedListener(resultado -> {
            String fecha = DateUtils.isoToDisplay(resultado.getFechaIso());
            String valor = DateUtils.formatValue(resultado.getValor());
            tvSelectedPointInfo.setText(getString(R.string.graf_point_selected, fecha, valor));
        });

        cargarPruebas();
    }

    private void cargarPruebas() {
        pruebas = pruebaDao.listarTodas();
        if (pruebas.isEmpty()) {
            mostrarVacio(getString(R.string.graf_empty_pruebas));
            return;
        }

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
                mostrarGraficaPrueba(pruebas.get(position));
            }
        });

        // Pre-select the first health test automatically for instant visualization
        PruebaSalud first = pruebas.get(0);
        actvPrueba.setText(first.toString(), false);
        mostrarGraficaPrueba(first);
    }

    private void mostrarGraficaPrueba(PruebaSalud prueba) {
        List<ResultadoPrueba> resultados = resultadoDao.listarPorPruebaAsc(prueba.getCodigo());
        if (resultados.isEmpty()) {
            mostrarVacio(getString(R.string.graf_empty_results, prueba.getNombre()));
            return;
        }

        cardEmpty.setVisibility(View.GONE);
        chartContentGroup.setVisibility(View.VISIBLE);

        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        double sum = 0.0;
        for (ResultadoPrueba r : resultados) {
            double val = r.getValor();
            if (val < min) min = val;
            if (val > max) max = val;
            sum += val;
        }

        double firstVal = resultados.get(0).getValor();
        double latestVal = resultados.get(resultados.size() - 1).getValor();
        double avg = sum / resultados.size();

        tvStatLatest.setText(DateUtils.formatValue(latestVal));
        tvStatMin.setText(DateUtils.formatValue(min));
        tvStatMax.setText(DateUtils.formatValue(max));
        tvStatAvg.setText(DateUtils.formatValue(avg));

        tvChartTitle.setText(prueba.getNombre() + " (" + prueba.getCodigo() + ")");
        tvSelectedPointInfo.setText(R.string.graf_chart_hint);
        chartView.setData(resultados);

        // Trend text
        if (resultados.size() == 1) {
            tvTrendSummary.setText(getString(R.string.graf_trend_single, DateUtils.formatValue(firstVal)));
        } else {
            double diff = latestVal - firstVal;
            String firstFmt = DateUtils.formatValue(firstVal);
            String latestFmt = DateUtils.formatValue(latestVal);
            if (Math.abs(diff) < 0.0001) {
                tvTrendSummary.setText(getString(R.string.graf_trend_equal, latestFmt));
            } else if (diff > 0) {
                tvTrendSummary.setText(getString(R.string.graf_trend_up, DateUtils.formatValue(diff), firstFmt, latestFmt));
            } else {
                tvTrendSummary.setText(getString(R.string.graf_trend_down, DateUtils.formatValue(Math.abs(diff)), firstFmt, latestFmt));
            }
        }
    }

    private void mostrarVacio(String message) {
        chartContentGroup.setVisibility(View.GONE);
        cardEmpty.setVisibility(View.VISIBLE);
        tvEmptyMsg.setText(message);
    }
}
