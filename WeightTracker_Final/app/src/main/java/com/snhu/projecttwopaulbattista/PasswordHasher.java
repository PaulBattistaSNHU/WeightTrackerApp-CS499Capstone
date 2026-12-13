
package com.snhu.projecttwopaulbattista;

import android.util.Base64;

import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordHasher {

    //---Hash Configuration---//
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH = 256;
    private static final int ITERATIONS = 600000;

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";


    //---Generate Password Hash---//
    public String hashPassword(String password) {

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }

        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        byte[] hash = generateHash(password, salt, ITERATIONS);

        return ITERATIONS + ":" +
                Base64.encodeToString(salt, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(hash, Base64.NO_WRAP);
    }


    //---Verify Password---//
    public boolean verifyPassword(String password, String storedHash) {

        if (password == null || storedHash == null) {
            return false;
        }

        try {
            String[] parts = storedHash.split(":", -1);

            if (parts.length != 3) {
                return false;
            }

            int iterations = Integer.parseInt(parts[0]);

            // Reject unreasonable iteration counts
            if (iterations <= 0 || iterations > ITERATIONS) {
                return false;
            }

            byte[] salt = Base64.decode(parts[1], Base64.NO_WRAP);
            byte[] expectedHash = Base64.decode(parts[2], Base64.NO_WRAP);

            if (salt.length != SALT_LENGTH ||
                    expectedHash.length != HASH_LENGTH / 8) {
                return false;
            }

            byte[] actualHash = generateHash(
                    password, salt, iterations
            );

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }


    //---PBKDF2 Calculation---//
    private byte[] generateHash(
            String password,
            byte[] salt,
            int iterations) {

        PBEKeySpec specification = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                HASH_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(specification).getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to hash password", e
            );

        } finally {
            specification.clearPassword();
        }
    }
}
