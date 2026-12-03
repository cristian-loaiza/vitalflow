package com.uniajc.aplicacion_salud.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uniajc.aplicacion_salud.data.model.PruebaSalud;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PruebaSaludDao {

    private final SaludDatabaseHelper dbHelper;

    public PruebaSaludDao(Context context) {
        this.dbHelper = SaludDatabaseHelper.getInstance(context);
    }

    public boolean existeCodigo(String codigo) {
        String normalized = codigo.trim().toUpperCase(Locale.ROOT);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                SaludDatabaseHelper.TABLE_PRUEBAS,
                new String[]{SaludDatabaseHelper.COL_PRU_CODIGO},
                "UPPER(" + SaludDatabaseHelper.COL_PRU_CODIGO + ") = ?",
                new String[]{normalized},
                null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    public boolean insertar(String codigo, String nombre) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(SaludDatabaseHelper.COL_PRU_CODIGO, codigo.trim().toUpperCase(Locale.ROOT));
        values.put(SaludDatabaseHelper.COL_PRU_NOMBRE, nombre.trim());
        long result = db.insert(SaludDatabaseHelper.TABLE_PRUEBAS, null, values);
        return result != -1;
    }

    public boolean actualizar(String codigo, String nuevoNombre) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(SaludDatabaseHelper.COL_PRU_NOMBRE, nuevoNombre.trim());
        int rows = db.update(
                SaludDatabaseHelper.TABLE_PRUEBAS,
                values,
                SaludDatabaseHelper.COL_PRU_CODIGO + " = ?",
                new String[]{codigo.trim()}
        );
        return rows > 0;
    }

    public boolean eliminar(String codigo) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(
                SaludDatabaseHelper.TABLE_PRUEBAS,
                SaludDatabaseHelper.COL_PRU_CODIGO + " = ?",
                new String[]{codigo.trim()}
        );
        return rows > 0;
    }

    public List<PruebaSalud> listarTodas() {
        List<PruebaSalud> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                SaludDatabaseHelper.TABLE_PRUEBAS,
                null,
                null,
                null,
                null,
                null,
                SaludDatabaseHelper.COL_PRU_NOMBRE + " COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                String codigo = cursor.getString(cursor.getColumnIndexOrThrow(SaludDatabaseHelper.COL_PRU_CODIGO));
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow(SaludDatabaseHelper.COL_PRU_NOMBRE));
                lista.add(new PruebaSalud(codigo, nombre));
            }
        }
        return lista;
    }
}
