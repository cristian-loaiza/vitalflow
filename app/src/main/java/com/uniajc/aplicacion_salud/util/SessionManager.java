package com.uniajc.aplicacion_salud.util;

import androidx.annotation.Nullable;

import com.uniajc.aplicacion_salud.data.model.Usuario;

public final class SessionManager {

    private static Usuario currentUser;

    private SessionManager() {
    }

    public static void setCurrentUser(@Nullable Usuario usuario) {
        currentUser = usuario;
    }

    @Nullable
    public static Usuario getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public static void clear() {
        currentUser = null;
    }
}
