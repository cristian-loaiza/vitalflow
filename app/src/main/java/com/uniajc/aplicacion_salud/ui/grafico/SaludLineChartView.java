package com.uniajc.aplicacion_salud.ui.grafico;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.uniajc.aplicacion_salud.data.model.ResultadoPrueba;
import com.uniajc.aplicacion_salud.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Modern custom interactive line chart for displaying health test measurements over time.
 */
public class SaludLineChartView extends View {

    public interface OnPointSelectedListener {
        void onPointSelected(ResultadoPrueba resultado);
    }

    private final List<ResultadoPrueba> data = new ArrayList<>();
    private final List<PointF> screenPoints = new ArrayList<>();
    private int selectedIndex = -1;
    @Nullable
    private OnPointSelectedListener listener;

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valueLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint areaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectedHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path linePath = new Path();
    private final Path areaPath = new Path();

    public SaludLineChartView(Context context) {
        super(context);
        init();
    }

    public SaludLineChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SaludLineChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        gridPaint.setColor(Color.parseColor("#DCE7F2"));
        gridPaint.setStrokeWidth(1f * density);
        gridPaint.setStyle(Paint.Style.STROKE);

        axisTextPaint.setColor(Color.parseColor("#52667D"));
        axisTextPaint.setTextSize(11f * density);
        axisTextPaint.setTextAlign(Paint.Align.RIGHT);

        valueLabelPaint.setColor(Color.parseColor("#0D2137"));
        valueLabelPaint.setTextSize(11f * density);
        valueLabelPaint.setFakeBoldText(true);
        valueLabelPaint.setTextAlign(Paint.Align.CENTER);

        linePaint.setColor(Color.parseColor("#1565C0"));
        linePaint.setStrokeWidth(3f * density);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        areaPaint.setStyle(Paint.Style.FILL);

        pointFillPaint.setColor(Color.parseColor("#1FA971"));
        pointFillPaint.setStyle(Paint.Style.FILL);

        pointStrokePaint.setColor(Color.WHITE);
        pointStrokePaint.setStrokeWidth(2.5f * density);
        pointStrokePaint.setStyle(Paint.Style.STROKE);

        selectedHaloPaint.setColor(Color.parseColor("#331B75F0"));
        selectedHaloPaint.setStyle(Paint.Style.FILL);
    }

    public void setOnPointSelectedListener(@Nullable OnPointSelectedListener listener) {
        this.listener = listener;
    }

    public void setData(List<ResultadoPrueba> results) {
        data.clear();
        if (results != null) {
            data.addAll(results);
        }
        selectedIndex = data.isEmpty() ? -1 : data.size() - 1;
        invalidate();
        if (listener != null && selectedIndex >= 0) {
            listener.onPointSelected(data.get(selectedIndex));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (data.isEmpty()) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        float padLeft = 48f * density;
        float padRight = 22f * density;
        float padTop = 28f * density;
        float padBottom = 34f * density;

        float width = getWidth();
        float height = getHeight();
        float plotWidth = Math.max(1f, width - padLeft - padRight);
        float plotHeight = Math.max(1f, height - padTop - padBottom);

        double minVal = Double.MAX_VALUE;
        double maxVal = -Double.MAX_VALUE;
        for (ResultadoPrueba r : data) {
            if (r.getValor() < minVal) minVal = r.getValor();
            if (r.getValor() > maxVal) maxVal = r.getValor();
        }

        double range = maxVal - minVal;
        if (range < 0.0001) {
            double margin = Math.max(Math.abs(maxVal) * 0.15, 5.0);
            minVal -= margin;
            maxVal += margin;
        } else {
            double margin = range * 0.15;
            minVal -= margin;
            maxVal += margin;
        }
        double finalRange = maxVal - minVal;

        // Draw horizontal grid lines and Y axis labels (5 ticks)
        int gridLines = 4;
        axisTextPaint.setTextAlign(Paint.Align.RIGHT);
        for (int i = 0; i <= gridLines; i++) {
            float fraction = (float) i / gridLines;
            float y = padTop + fraction * plotHeight;
            canvas.drawLine(padLeft, y, width - padRight, y, gridPaint);

            double labelVal = maxVal - fraction * finalRange;
            String text = DateUtils.formatValue(labelVal);
            canvas.drawText(text, padLeft - 8f * density, y + 4f * density, axisTextPaint);
        }

        // Compute screen points
        screenPoints.clear();
        int count = data.size();
        for (int i = 0; i < count; i++) {
            float x = (count == 1)
                    ? padLeft + plotWidth / 2f
                    : padLeft + (plotWidth * i) / (count - 1);
            float normY = (float) ((data.get(i).getValor() - minVal) / finalRange);
            float y = padTop + plotHeight * (1f - normY);
            screenPoints.add(new PointF(x, y));
        }

        // Build line & area paths
        linePath.reset();
        areaPath.reset();
        for (int i = 0; i < screenPoints.size(); i++) {
            PointF pt = screenPoints.get(i);
            if (i == 0) {
                linePath.moveTo(pt.x, pt.y);
                areaPath.moveTo(pt.x, padTop + plotHeight);
                areaPath.lineTo(pt.x, pt.y);
            } else {
                linePath.lineTo(pt.x, pt.y);
                areaPath.lineTo(pt.x, pt.y);
            }
        }
        if (count > 1) {
            PointF last = screenPoints.get(count - 1);
            areaPath.lineTo(last.x, padTop + plotHeight);
            areaPath.close();

            areaPaint.setShader(new LinearGradient(
                    0f, padTop, 0f, padTop + plotHeight,
                    Color.parseColor("#441FA971"),
                    Color.parseColor("#001565C0"),
                    Shader.TileMode.CLAMP
            ));
            canvas.drawPath(areaPath, areaPaint);
            canvas.drawPath(linePath, linePaint);
        }

        // Draw X-axis date labels (avoid overlap)
        axisTextPaint.setTextAlign(Paint.Align.CENTER);
        int maxXLabels = Math.min(count, 5);
        int step = count <= maxXLabels ? 1 : (int) Math.ceil((double) (count - 1) / (maxXLabels - 1));
        for (int i = 0; i < count; i++) {
            boolean isFirstOrLast = (i == 0 || i == count - 1);
            if (isFirstOrLast || (i % step == 0)) {
                PointF pt = screenPoints.get(i);
                String shortDate = DateUtils.isoToShortChart(data.get(i).getFechaIso());
                canvas.drawText(shortDate, pt.x, height - 8f * density, axisTextPaint);
            }
        }

        // Draw points & value labels
        float pointRadius = 5.5f * density;
        float selectedRadius = 7.5f * density;
        for (int i = 0; i < count; i++) {
            PointF pt = screenPoints.get(i);
            boolean isSelected = (i == selectedIndex);
            if (isSelected) {
                canvas.drawCircle(pt.x, pt.y, 15f * density, selectedHaloPaint);
                pointFillPaint.setColor(Color.parseColor("#1565C0"));
                canvas.drawCircle(pt.x, pt.y, selectedRadius, pointFillPaint);
                canvas.drawCircle(pt.x, pt.y, selectedRadius, pointStrokePaint);
                canvas.drawText(
                        DateUtils.formatValue(data.get(i).getValor()),
                        pt.x,
                        Math.max(14f * density, pt.y - 14f * density),
                        valueLabelPaint
                );
            } else {
                pointFillPaint.setColor(Color.parseColor("#1FA971"));
                canvas.drawCircle(pt.x, pt.y, pointRadius, pointFillPaint);
                canvas.drawCircle(pt.x, pt.y, pointRadius, pointStrokePaint);
                if (count <= 7) {
                    canvas.drawText(
                            DateUtils.formatValue(data.get(i).getValor()),
                            pt.x,
                            Math.max(14f * density, pt.y - 11f * density),
                            valueLabelPaint
                    );
                }
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (screenPoints.isEmpty()) {
            return super.onTouchEvent(event);
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
            float touchX = event.getX();
            float touchY = event.getY();
            int nearestIndex = -1;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < screenPoints.size(); i++) {
                PointF pt = screenPoints.get(i);
                float dx = pt.x - touchX;
                float dy = pt.y - touchY;
                float dist = (float) Math.hypot(dx, dy);
                if (dist < bestDist) {
                    bestDist = dist;
                    nearestIndex = i;
                }
            }
            if (nearestIndex >= 0 && nearestIndex != selectedIndex) {
                selectedIndex = nearestIndex;
                invalidate();
                if (listener != null) {
                    listener.onPointSelected(data.get(selectedIndex));
                }
            }
            performClick();
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
