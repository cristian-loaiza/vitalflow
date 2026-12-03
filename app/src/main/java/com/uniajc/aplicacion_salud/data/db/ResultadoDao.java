package com.uniajc.aplicacion_salud.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.Nullable;

import com.uniajc.aplicacion_salud.data.model.ResultadoPrueba;

import java.util.ArrayList;
import java.util.List;

public class ResultadoDao {

    private final SaludDatabaseHelper dbHelper;

    public ResultadoDao(Context context) {
        this.dbHelper = SaludDatabaseHelper.getInstance(context);
    }

    public boolean insertar(String codigoPrueba, String usuarioLogin, double valor, String fechaIso) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(SaludDatabaseHelper.COL_RES_CODIGO_PRUEBA, codigoPrueba);
        values.put(SaludDatabaseHelper.COL_RES_USUARIO_LOGIN, usuarioLogin);
        values.put(SaludDatabaseHelper.COL_RES_VALOR, valor);
        values.put(SaludDatabaseHelper.COL_RES_FECHA, fechaIso);
        long id = db.insert(SaludDatabaseHelper.TABLE_RESULTADOS, null, values);
        return id != -1;
    }

    public boolean eliminar(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(
                SaludDatabaseHelper.TABLE_RESULTADOS,
                SaludDatabaseHelper.COL_RES_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
        return rows > 0;
    }

    /**
     * Lists health test results sorted descending by date (newest first),
     * optionally filtered by a specific health test code.
     */
    public List<ResultadoPrueba> listarOrdenadoDesc(@Nullable String codigoPruebaFiltro) {
        List<ResultadoPrueba> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT r.").append(SaludDatabaseHelper.COL_RES_ID)
                .append(", r.").append(SaludDatabaseHelper.COL_RES_CODIGO_PRUEBA)
                .append(", p.").append(SaludDatabaseHelper.COL_PRU_NOMBRE)
                .append(", r.").append(SaludDatabaseHelper.COL_RES_USUARIO_LOGIN)
                .append(", r.").append(SaludDatabaseHelper.COL_RES_VALOR)
                .append(", r.").append(SaludDatabaseHelper.COL_RES_FECHA)
                .append(" FROM ").append(SaludDatabaseHelper.TABLE_RESULTADOS).append(" r")
                .append(" INNER JOIN ").append(SaludDatabaseHelper.TABLE_PRUEBAS).append(" p")
                .append(" ON r.").append(SaludDatabaseHelper.COL_RES_CODIGO_PRUEBA)
                .append(" = p.").append(SaludDatabaseHelper.COL_PRU_CODIGO);

        String[] args = null;
        if (codigoPruebaFiltro != null && !codigoPruebaFiltro.trim().isEmpty()) {
            sql.append(" WHERE r.").append(SaludDatabaseHelper.COL_RES_CODIGO_PRUEBA).append(" = ?");
            args = new String[]{codigoPruebaFiltro.trim()};
        }

        sql.append(" ORDER BY r.").append(SaludDatabaseHelper.COL_RES_FECHA).append(" DESC, r.")
                .append(SaludDatabaseHelper.COL_RES_ID).append(" DESC");

        try (Cursor cursor = db.rawQuery(sql.toString(), args)) {
            while (cursor.moveToNext()) {
                lista.add(mapCursor(cursor));
            }
        }
        return lista;
    }

    /**
     * Lists results for a single health test in ascending chronological order for charting.
     */
    public List<ResultadoPrueba> listarPorPruebaAsc(String codigoPrueba) {
        List<ResultadoPrueba> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT r." + SaludDatabaseHelper.COL_RES_ID
                + ", r." + SaludDatabaseHelper.COL_RES_CODIGO_PRUEBA
                + ", p." + SaludDatabaseHelper.COL_PRU_NOMBRE
                + ", r." + SaludDatabaseHelper.COL_RES_USUARIO_LOGIN
                + ", r." + SaludDatabaseHelper.COL_RES_VALOR
                + ", r." + SaludDatabaseHelper.COL_RES_FECHA
                + " FROM " + SaludDatabaseHelper.TABLE_RESULTADOS + " r"
                + " INNER JOIN " + SaludDatabaseHelper.TABLE_PRUEBAS + " p"
                + " ON r." + SaludDatabaseHelper.COL_RES_CODIGO_PRUEBA
                + " = p." + SaludDatabaseHelper.COL_PRU_CODIGO
                + " WHERE r." + SaludDatabaseHelper.COL_RES_CODIGO_PRUEBA + " = ?"
                + " ORDER BY r." + SaludDatabaseHelper.COL_RES_FECHA + " ASC, r."
                + SaludDatabaseHelper.COL_RES_ID + " ASC";

        try (Cursor cursor = db.rawQuery(sql, new String[]{codigoPrueba})) {
            while (cursor.moveToNext()) {
                lista.add(mapCursor(cursor));
            }
        }
        return lista;
    }

    private ResultadoPrueba mapCursor(Cursor cursor) {
        long id = cursor.getLong(0);
        String codigo = cursor.getString(1);
        String nombre = cursor.getString(2);
        String login = cursor.getString(3);
        double valor = cursor.getDouble(4);
        String fecha = cursor.getString(5);
        return new ResultadoPrueba(id, codigo, nombre, login, valor, fecha);
    }
}
