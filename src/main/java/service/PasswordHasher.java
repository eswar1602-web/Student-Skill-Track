package service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordHasher {
    private static final int ITERATIONS = 210_000, KEY_LENGTH = 256, SALT_BYTES = 16;
    private PasswordHasher() { }
    public static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES]; new SecureRandom().nextBytes(salt);
        return "pbkdf2$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(derive(password.toCharArray(), salt, ITERATIONS));
    }
    public static boolean isHash(String stored) { return stored != null && stored.startsWith("pbkdf2$"); }
    public static boolean matches(String password, String stored) {
        try {
            String[] p = stored.split("\\$", -1);
            if (p.length != 4 || !"pbkdf2".equals(p[0])) return false;
            byte[] actual = derive(password.toCharArray(), Base64.getDecoder().decode(p[2]), Integer.parseInt(p[1]));
            return java.security.MessageDigest.isEqual(actual, Base64.getDecoder().decode(p[3]));
        } catch (Exception e) { return false; }
    }
    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(password, salt, iterations, KEY_LENGTH)).getEncoded(); }
        catch (Exception e) { throw new IllegalStateException("Password hashing is unavailable", e); }
    }
}
