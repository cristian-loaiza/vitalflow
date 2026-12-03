package com.uniajc.aplicacion_salud.data.model;

public class Usuario {

    public static final String PERFIL_NORMAL = "Usuario Normal";
    public static final String PERFIL_ADMIN = "Administrador";
    public static final String ESTADO_ACTIVO = "Activo";
    public static final String ESTADO_INACTIVO = "Inactivo";

    private final String login;
    private final String nombreCompleto;
    private final String contrasenaHash;
    private final String perfil;
    private final String estado;

    public Usuario(String login, String nombreCompleto, String contrasenaHash, String perfil, String estado) {
        this.login = login;
        this.nombreCompleto = nombreCompleto;
        this.contrasenaHash = contrasenaHash;
        this.perfil = perfil;
        this.estado = estado;
    }

    public String getLogin() {
        return login;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public String getPerfil() {
        return perfil;
    }

    public String getEstado() {
        return estado;
    }

    public boolean isActivo() {
        return ESTADO_ACTIVO.equalsIgnoreCase(estado);
    }

    public boolean isAdmin() {
        return PERFIL_ADMIN.equalsIgnoreCase(perfil);
    }
}
