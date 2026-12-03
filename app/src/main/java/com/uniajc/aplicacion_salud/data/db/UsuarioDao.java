package com.uniajc.aplicacion_salud.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.Nullable;

import com.uniajc.aplicacion_salud.data.model.Usuario;
import com.uniajc.aplicacion_salud.util.HashUtils;

import java.util.ArrayList;
import java.util.List;

public class UsuarioDao {

    public enum AuthStatus {
        SUCCESS,
        INVALID_CREDENTIALS,
        INACTIVE_USER
    }

    public static class AuthResult {
        public final AuthStatus status;
        @Nullable
        public final Usuario usuario;

        public AuthResult(AuthStatus status, @Nullable Usuario usuario) {
            this.status = status;
            this.usuario = usuario;
        }
    }

    private final SaludDatabaseHelper dbHelper;

    public UsuarioDao(Context context) {
        this.dbHelper = SaludDatabaseHelper.getInstance(context);
    }

    public AuthResult autenticar(String login, String plainPassword) {
        String cleanLogin = login.trim();
        String expectedHash = HashUtils.sha256(plainPassword);
        Usuario usuario = obtenerPorLogin(cleanLogin);

        if (usuario == null || !usuario.getContrasenaHash().equalsIgnoreCase(expectedHash)) {
            return new AuthResult(AuthStatus.INVALID_CREDENTIALS, null);
        }
        if (!usuario.isActivo()) {
            return new AuthResult(AuthStatus.INACTIVE_USER, usuario);
        }
        return new AuthResult(AuthStatus.SUCCESS, usuario);
    }

    @Nullable
    public Usuario obtenerPorLogin(String login) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                SaludDatabaseHelper.TABLE_USUARIOS,
                null,
                SaludDatabaseHelper.COL_USR_LOGIN + " = ?",
                new String[]{login.trim()},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return mapCursor(cursor);
            }
        }
        return null;
    }

    public boolean existeLogin(String login) {
        return obtenerPorLogin(login) != null;
    }

    public boolean insertar(String login, String nombreCompleto, String plainPassword,
                            String perfil, String estado) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(SaludDatabaseHelper.COL_USR_LOGIN, login.trim());
        values.put(SaludDatabaseHelper.COL_USR_NOMBRE, nombreCompleto.trim());
        values.put(SaludDatabaseHelper.COL_USR_CONTRASENA, HashUtils.sha256(plainPassword));
        values.put(SaludDatabaseHelper.COL_USR_PERFIL, perfil);
        values.put(SaludDatabaseHelper.COL_USR_ESTADO, estado);
        long result = db.insert(SaludDatabaseHelper.TABLE_USUARIOS, null, values);
        return result != -1;
    }

    public boolean actualizar(String login, String nombreCompleto, @Nullable String newPlainPassword,
                              String perfil, String estado) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(SaludDatabaseHelper.COL_USR_NOMBRE, nombreCompleto.trim());
        if (newPlainPassword != null && !newPlainPassword.isEmpty()) {
            values.put(SaludDatabaseHelper.COL_USR_CONTRASENA, HashUtils.sha256(newPlainPassword));
        }
        values.put(SaludDatabaseHelper.COL_USR_PERFIL, perfil);
        values.put(SaludDatabaseHelper.COL_USR_ESTADO, estado);

        int rows = db.update(
                SaludDatabaseHelper.TABLE_USUARIOS,
                values,
                SaludDatabaseHelper.COL_USR_LOGIN + " = ?",
                new String[]{login.trim()}
        );
        return rows > 0;
    }

    public boolean cambiarEstado(String login, String nuevoEstado) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(SaludDatabaseHelper.COL_USR_ESTADO, nuevoEstado);
        int rows = db.update(
                SaludDatabaseHelper.TABLE_USUARIOS,
                values,
                SaludDatabaseHelper.COL_USR_LOGIN + " = ?",
                new String[]{login.trim()}
        );
        return rows > 0;
    }

    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                SaludDatabaseHelper.TABLE_USUARIOS,
                null,
                null,
                null,
                null,
                null,
                SaludDatabaseHelper.COL_USR_LOGIN + " ASC")) {
            while (cursor.moveToNext()) {
                lista.add(mapCursor(cursor));
            }
        }
        return lista;
    }

    private Usuario mapCursor(Cursor cursor) {
        String login = cursor.getString(cursor.getColumnIndexOrThrow(SaludDatabaseHelper.COL_USR_LOGIN));
        String nombre = cursor.getString(cursor.getColumnIndexOrThrow(SaludDatabaseHelper.COL_USR_NOMBRE));
        String hash = cursor.getString(cursor.getColumnIndexOrThrow(SaludDatabaseHelper.COL_USR_CONTRASENA));
        String perfil = cursor.getString(cursor.getColumnIndexOrThrow(SaludDatabaseHelper.COL_USR_PERFIL));
        String estado = cursor.getString(cursor.getColumnIndexOrThrow(SaludDatabaseHelper.COL_USR_ESTADO));
        return new Usuario(login, nombre, hash, perfil, estado);
    }
}
