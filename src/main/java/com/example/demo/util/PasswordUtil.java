package com.example.demo.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {

    private static final int ITERACIONES = 210000;

    private static byte[] derivar(
            String password,
            byte[] salt,
            int iteraciones) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iteraciones,
                256
        );

        try {
            return SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            spec.clearPassword();
        }
    }

    public static String generarHash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] hash = derivar(password, salt, ITERACIONES);

        return ITERACIONES + ":"
                + Base64.getEncoder().encodeToString(salt)
                + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificar(
            String password,
            String almacenado) {

        try {
            String[] partes = almacenado.split(":");

            int iteraciones = Integer.parseInt(partes[0]);
            byte[] salt = Base64.getDecoder().decode(partes[1]);
            byte[] esperado = Base64.getDecoder().decode(partes[2]);

            return MessageDigest.isEqual(
                    esperado,
                    derivar(password, salt, iteraciones)
            );

        } catch (Exception e) {
            return false;
        }
    }
}
