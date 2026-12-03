package com.uniajc.aplicacion_salud.data.model;

public class ResultadoPrueba {

    private final long id;
    private final String codigoPrueba;
    private final String nombrePrueba;
    private final String usuarioLogin;
    private final double valor;
    private final String fechaIso;

    public ResultadoPrueba(long id, String codigoPrueba, String nombrePrueba,
                           String usuarioLogin, double valor, String fechaIso) {
        this.id = id;
        this.codigoPrueba = codigoPrueba;
        this.nombrePrueba = nombrePrueba;
        this.usuarioLogin = usuarioLogin;
        this.valor = valor;
        this.fechaIso = fechaIso;
    }

    public long getId() {
        return id;
    }

    public String getCodigoPrueba() {
        return codigoPrueba;
    }

    public String getNombrePrueba() {
        return nombrePrueba;
    }

    public String getUsuarioLogin() {
        return usuarioLogin;
    }

    public double getValor() {
        return valor;
    }

    public String getFechaIso() {
        return fechaIso;
    }
}
