package com.example.demo.util;

import javafx.scene.Scene;
import java.util.prefs.Preferences;

public final class TemaUtil {

    private static final Preferences preferencias =
            Preferences.userNodeForPackage(TemaUtil.class);

    private static boolean oscuro =
            preferencias.getBoolean("modoOscuro", false);

    private TemaUtil() {
    }

    public static boolean esOscuro() {
        return oscuro;
    }

    public static void cambiarTema(Scene scene, boolean modoOscuro) {

        oscuro = modoOscuro;

        aplicarTema(scene);

        preferencias.putBoolean("modoOscuro", oscuro);
    }

    public static void aplicarTema(Scene scene) {

        if (scene == null) {
            return;
        }

        var recurso = TemaUtil.class.getResource("/dark.css");

        if (recurso == null) {
            throw new IllegalStateException("No se encontró dark.css");
        }

        String css = recurso.toExternalForm();

        scene.getStylesheets().remove(css);

        if (oscuro) {
            scene.getStylesheets().add(css);
        }
    }
}