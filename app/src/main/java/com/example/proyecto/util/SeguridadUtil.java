package com.example.proyecto.util;

import android.util.Base64;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Clase de utilidad para el cifrado y verificación segura de contraseñas
 * mediante el algoritmo PBKDF2 con HmacSHA256 y sal aleatoria.
 */
public final class SeguridadUtil {

    private static final int LONGITUD_SAL = 16;
    private static final int ITERACIONES = 10000;
    private static final int LONGITUD_CLAVE = 256;

    /**
     * Constructor privado para prevenir la instanciación de esta clase de utilidad.
     */
    private SeguridadUtil() {
    }

    /**
     * Genera un hash seguro para una contraseña utilizando PBKDF2 con sal aleatoria.
     *
     * @param password la contraseña en texto plano
     * @return una cadena codificada en Base64 que contiene la sal y el hash separados por dos puntos
     */
    public static String generarHash(String password) {
        byte[] sal = new byte[LONGITUD_SAL];
        new SecureRandom().nextBytes(sal);
        byte[] hash = derivar(password, sal);
        return Base64.encodeToString(sal, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(hash, Base64.NO_WRAP);
    }

    /**
     * Verifica si una contraseña ingresada coincide con un hash previamente almacenado.
     *
     * @param password la contraseña en texto plano ingresada por el usuario
     * @param almacenado la cadena formateada en Base64 con la sal y el hash esperado
     * @return true si la contraseña coincide con el hash almacenado, false en caso contrario
     */
    public static boolean verificar(String password, String almacenado) {
        String[] partes = almacenado.split(":");
        if (partes.length != 2) {
            return false;
        }
        byte[] sal = Base64.decode(partes[0], Base64.NO_WRAP);
        byte[] esperado = Base64.decode(partes[1], Base64.NO_WRAP);
        byte[] calculado = derivar(password, sal);
        return MessageDigest.isEqual(esperado, calculado);
    }

    /**
     * Deriva la clave secreta a partir de la contraseña y la sal usando PBKDF2WithHmacSHA256.
     *
     * @param password la contraseña de origen
     * @param sal los bytes de sal aleatoria
     * @return los bytes generados por la función de derivación de clave
     * @throws IllegalStateException si el algoritmo o la especificación de clave no son válidos
     */
    private static byte[] derivar(String password, byte[] sal) {
        try {
            PBEKeySpec especificacion = new PBEKeySpec(password.toCharArray(), sal, ITERACIONES, LONGITUD_CLAVE);
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return fabrica.generateSecret(especificacion).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("No se pudo generar el hash de la contraseña", e);
        }
    }
}