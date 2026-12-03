package com.uniajc.aplicacion_salud.data.model;

import androidx.annotation.NonNull;

public class PruebaSalud {

    private final String codigo;
    private final String nombre;

    public PruebaSalud(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    @NonNull
    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }
}
