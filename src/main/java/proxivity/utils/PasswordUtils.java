package proxivity.utils;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;

/**
 * Utility for hashing and verifying passwords using Argon2id.
 *
 * Usage:
 * - `String hash = PasswordUtils.hashPassword(plainPassword);`
 * - `boolean ok = PasswordUtils.verifyPassword(hash, attempt);`
 */
public final class PasswordUtils {

    private static final Argon2 ARGON2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);

    // Recommended parameters: iterations, memory (KB), parallelism
    private static final int ITERATIONS = 3;
    private static final int MEMORY_KB = 1 << 12; // 4096 KB
    private static final int PARALLELISM = 1;

    private PasswordUtils() {}

    public static String hashPassword(String plain) {
        if (plain == null) return null;
        // produces encoded hash which contains parameters and salt
        return ARGON2.hash(ITERATIONS, MEMORY_KB, PARALLELISM, plain.toCharArray());
    }

    public static boolean verifyPassword(String hash, String plain) {
        if (hash == null || plain == null) return false;
        try {
            return ARGON2.verify(hash, plain.toCharArray());
        } catch (Exception e) {
            return false;
        }
    }
}
