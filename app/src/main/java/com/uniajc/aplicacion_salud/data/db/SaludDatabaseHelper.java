package com.uniajc.aplicacion_salud.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.uniajc.aplicacion_salud.data.model.Usuario;
import com.uniajc.aplicacion_salud.util.HashUtils;

public class SaludDatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "vitalflow_salud.db";
    private static final int DATABASE_VERSION = 1;

    // Table: usuarios
    public static final String TABLE_USUARIOS = "usuarios";
    public static final String COL_USR_LOGIN = "login";
    public static final String COL_USR_NOMBRE = "nombre_completo";
    public static final String COL_USR_CONTRASENA = "contrasena";
    public static final String COL_USR_PERFIL = "perfil";
    public static final String COL_USR_ESTADO = "estado";

    // Table: pruebas_salud
    public static final String TABLE_PRUEBAS = "pruebas_salud";
    public static final String COL_PRU_CODIGO = "codigo";
    public static final String COL_PRU_NOMBRE = "nombre";

    // Table: resultados_salud
    public static final String TABLE_RESULTADOS = "resultados_salud";
    public static final String COL_RES_ID = "id";
    public static final String COL_RES_CODIGO_PRUEBA = "codigo_prueba";
    public static final String COL_RES_USUARIO_LOGIN = "usuario_login";
    public static final String COL_RES_VALOR = "valor";
    public static final String COL_RES_FECHA = "fecha";

    private static volatile SaludDatabaseHelper instance;

    public static SaludDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (SaludDatabaseHelper.class) {
                if (instance == null) {
                    instance = new SaludDatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private SaludDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsuarios = "CREATE TABLE " + TABLE_USUARIOS + " ("
                + COL_USR_LOGIN + " TEXT PRIMARY KEY, "
                + COL_USR_NOMBRE + " TEXT NOT NULL, "
                + COL_USR_CONTRASENA + " TEXT NOT NULL, "
                + COL_USR_PERFIL + " TEXT NOT NULL, "
                + COL_USR_ESTADO + " TEXT NOT NULL"
                + ");";

        String createPruebas = "CREATE TABLE " + TABLE_PRUEBAS + " ("
                + COL_PRU_CODIGO + " TEXT PRIMARY KEY, "
                + COL_PRU_NOMBRE + " TEXT NOT NULL"
                + ");";

        String createResultados = "CREATE TABLE " + TABLE_RESULTADOS + " ("
                + COL_RES_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_RES_CODIGO_PRUEBA + " TEXT NOT NULL, "
                + COL_RES_USUARIO_LOGIN + " TEXT NOT NULL, "
                + COL_RES_VALOR + " REAL NOT NULL, "
                + COL_RES_FECHA + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + COL_RES_CODIGO_PRUEBA + ") REFERENCES "
                + TABLE_PRUEBAS + "(" + COL_PRU_CODIGO + ") ON DELETE CASCADE, "
                + "FOREIGN KEY(" + COL_RES_USUARIO_LOGIN + ") REFERENCES "
                + TABLE_USUARIOS + "(" + COL_USR_LOGIN + ") ON DELETE CASCADE"
                + ");";

        db.execSQL(createUsuarios);
        db.execSQL(createPruebas);
        db.execSQL(createResultados);

        // Seed default test users (passwords hashed with SHA-256).
        // Health tests table intentionally starts empty per project requirements.
        seedUsuario(db, "admin", "Cristian Loaiza", "admin123",
                Usuario.PERFIL_ADMIN, Usuario.ESTADO_ACTIVO);
        seedUsuario(db, "usuario", "Keren Benavides", "123456",
                Usuario.PERFIL_NORMAL, Usuario.ESTADO_ACTIVO);
        seedUsuario(db, "inactivo", "Nestor Rico", "123456",
                Usuario.PERFIL_NORMAL, Usuario.ESTADO_INACTIVO);
    }

    private void seedUsuario(SQLiteDatabase db, String login, String nombreCompleto,
                             String plainPassword, String perfil, String estado) {
        ContentValues values = new ContentValues();
        values.put(COL_USR_LOGIN, login);
        values.put(COL_USR_NOMBRE, nombreCompleto);
        values.put(COL_USR_CONTRASENA, HashUtils.sha256(plainPassword));
        values.put(COL_USR_PERFIL, perfil);
        values.put(COL_USR_ESTADO, estado);
        db.insert(TABLE_USUARIOS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESULTADOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRUEBAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIOS);
        onCreate(db);
    }
}
