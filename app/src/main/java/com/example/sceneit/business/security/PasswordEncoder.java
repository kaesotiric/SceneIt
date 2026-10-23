package com.example.sceneit.business.security;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Encodes, or hashes the password using PBKDF2 with HMAC-SHA-256.<br/>
 * Not using other hashing algorithms for now, so to keep YAGNI and KISS, no interface is implemented.
 *
 * <p>References:<br/>
 * <a href=https://docs.oracle.com/en/java/javase/11/security/java-cryptography-architecture-jca-reference-guide.html>
 *      Java Cryptography Architecture (JCA) Reference Guide
 * </a><br/>
 * <a href=https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html#pbkdf2>
 *      Password Storage Cheat Sheet / PBKDF2
 * </a><br/>
 * <a href=https://docs.oracle.com/en/java/javase/17/docs/api/java.base/javax/crypto/package-summary.html>
 *      java 17 javax.crypto API doc
 * </a><br/>
 * <a href=https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/security/package-summary.html>
 *      java 17 java.security API doc
 * </a><br/></p>
 */
public class PasswordEncoder {

    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;
    private static final String SEPARATOR = "$";

    /**
     * Encode the raw password with PBKDF2 using HMAC-SHA-256.<br/>
     * Note that the encoded password has hash method name, number of iterations, salt and derived
     *  password concatenated in order.<br/>
     * Note that salt and derived password is stored after encoding
     *  into a string using Base64, to facilitate storage in the database.
     *
     * @param password the raw password that the user entered
     * @return the encoded password
     *
     * @see java.util.Base64
     */
    public String encode(String password){
        byte[] salt = getSalt();
        byte[] derived = derive(password, salt, ITERATIONS);
        String encodedPassword = Base64.getEncoder().encodeToString(derived);
        String encodedSalt = Base64.getEncoder().encodeToString(salt);
        return "pbkdf2_hmac_sha256"
                + SEPARATOR + ITERATIONS
                + SEPARATOR + encodedSalt
                + SEPARATOR + encodedPassword;
    }

    /**
     * Verifies password obtained from database matches the submitted raw password after it is also
     *  encoded.<br/>
     * Note that both password is never decoded.
     *
     * @param rawPassword the raw password to encode and match
     * @param encodedPassword the encoded password from database to compare with
     * @return true if the raw password, after encoding, matches the encoded password from database;
     *      false otherwise
     *
     * @see java.util.Base64
     * @see java.security.MessageDigest
     */
    public boolean matches(String rawPassword, String encodedPassword){
        // for reference: parts[] = { hashAlgorithm, numIterations, encodedSalt, encodedPassword }
        String[] parts = encodedPassword.split("\\" + SEPARATOR);
        int iterations = Integer.parseInt(parts[1]);
        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] expectedPassword = Base64.getDecoder().decode(parts[3]);
        byte[] actualPassword = derive(rawPassword, salt, iterations);
        return MessageDigest.isEqual(expectedPassword, actualPassword);
    }

    /**
     * Derives a password using PBKDF2 with HMAC-SHA-256.
     *
     * @param password the raw password to be processed
     * @param salt a randomly generated salt
     * @param iterations the number of iterations used in derivation process
     * @return a byte array containing the derived password
     *
     * @see javax.crypto.SecretKeyFactory
     * @see javax.crypto.spec.PBEKeySpec
     */
    private byte[] derive(String password, byte[] salt, int iterations){
        PBEKeySpec pbeKey = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH);
        try{
            // have JCA select a registered provider that supports PBKDF2 with HMAC-SHA-256
            // in this case (based on openjdk 17.0.17), would use com.sun.crypto.provider.PBKDF2Core,
            //  which gives PBKDF2KeyImpl with prfAlgo being HmacSHA256
            SecretKeyFactory secretKeyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            // have the provider perform the derivation and return the result
            return secretKeyFactory.generateSecret(pbeKey).getEncoded();
        }catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            // current environment stops us to derive from the password, possibly because something
            //  went wrong in run environments or internal arguments. Cause is kept to locate the reason.
            throw new IllegalStateException("PBKDF2 algorithm failed for password hashing", e);
        }finally {
            // clear raw password to ensure raw password not leaked
            pbeKey.clearPassword();
        }
    }

    /**
     * Generate a secure random byte array as salt.
     * @return the randomly generated salt, as a byte array
     *
     * @see java.security.SecureRandom
     */
    private byte[] getSalt(){
        SecureRandom secureRandom = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return salt;
    }

}
