package me.Business.usuario;

import me.Business.excepcion.BusinessLogicException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

final class Contrasenias {
    private static final int ITERACIONES = 600000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Contrasenias() {
    }

    static String generar(String contrasenia) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = calcular(contrasenia, salt);
        return "PBKDF2$" + ITERACIONES + "$" + Base64.getEncoder().encodeToString(salt) + "$" +
                Base64.getEncoder().encodeToString(hash);
    }

    static boolean verificar(String contrasenia, String valorGuardado) {
        if (contrasenia == null || valorGuardado == null || contrasenia.length() > 128) return false;
        String[] partes = valorGuardado.split("\\$");
        if (partes.length != 4 || !"PBKDF2".equals(partes[0]) ||
                !String.valueOf(ITERACIONES).equals(partes[1])) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            if (salt.length != 16 || esperado.length != 32) return false;
            return MessageDigest.isEqual(esperado, calcular(contrasenia, salt));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] calcular(String contrasenia, byte[] salt) {
        PBEKeySpec especificacion = new PBEKeySpec(contrasenia.toCharArray(), salt, ITERACIONES, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new BusinessLogicException("No se pudo proteger la contraseña.", e);
        } finally {
            especificacion.clearPassword();
        }
    }
}
