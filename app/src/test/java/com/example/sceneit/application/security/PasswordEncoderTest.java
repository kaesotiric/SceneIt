package com.example.sceneit.application.security;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sceneit.business.services.security.PasswordEncoder;

import java.util.Base64;

public class PasswordEncoderTest {

    @Test
    public void encode_shouldGiveEncodedPassword(){
        String rawPassword = "p@ssword123";
        PasswordEncoder passwordEncoder = new PasswordEncoder();
        String encodedPassword = passwordEncoder.encode(rawPassword);
        String[] parts = encodedPassword.split("\\$");

        assertNotNull(encodedPassword);
        assertFalse(encodedPassword.isBlank());
        assertEquals(4, parts.length);
        assertEquals("pbkdf2_hmac_sha256", parts[0]);
        assertEquals("600000", parts[1]);
        assertEquals(16, Base64.getDecoder().decode(parts[2]).length);
        assertEquals(256/8, Base64.getDecoder().decode(parts[3]).length);
    }

    @Test
    public void encode_shouldHaveDifferentSalt(){
        String rawPassword = "p@ssword123";
        PasswordEncoder passwordEncoder = new PasswordEncoder();
        String encodedPassword1 = passwordEncoder.encode(rawPassword);
        String encodedPassword2 = passwordEncoder.encode(rawPassword);
        String[] parts1 = encodedPassword1.split("\\$");
        String[] parts2 = encodedPassword2.split("\\$");

        assertNotEquals(parts1[2], parts2[2]);
    }

    @Test
    public void encode_shouldHaveDifferentDerivedPassword_forSamePassword(){
        String rawPassword = "p@ssword123";
        PasswordEncoder passwordEncoder = new PasswordEncoder();
        String encodedPassword1 = passwordEncoder.encode(rawPassword);
        String encodedPassword2 = passwordEncoder.encode(rawPassword);
        String[] parts1 = encodedPassword1.split("\\$");
        String[] parts2 = encodedPassword2.split("\\$");

        assertNotEquals(parts1[3], parts2[3]);
    }

    @Test
    public void encode_shouldHaveDifferentDerivedPassword_forDifferentPasswords(){
        String rawPassword1 = "p@ssword123";
        String rawPassword2 = "p@ssword456";
        PasswordEncoder passwordEncoder = new PasswordEncoder();
        String encodedPassword1 = passwordEncoder.encode(rawPassword1);
        String encodedPassword2 = passwordEncoder.encode(rawPassword2);
        String[] parts1 = encodedPassword1.split("\\$");
        String[] parts2 = encodedPassword2.split("\\$");

        assertNotEquals(parts1[3], parts2[3]);
    }

    @Test
    public void matches_shouldReturnTrue_onSamePassword(){
        String rawPassword = "p@ssword123";
        PasswordEncoder passwordEncoder = new PasswordEncoder();
        String encodedPassword = passwordEncoder.encode(rawPassword);
        boolean matches = passwordEncoder.matches(rawPassword, encodedPassword);

        assertTrue(matches);
    }

    @Test
    public void matches_shouldReturnFalse_onDifferentPasswords(){
        String expectedRawPassword = "p@ssword123";
        String actualRawPassword = "password123";
        PasswordEncoder passwordEncoder = new PasswordEncoder();
        String encodedPassword = passwordEncoder.encode(expectedRawPassword);
        boolean matches = passwordEncoder.matches(actualRawPassword, encodedPassword);

        assertFalse(matches);
    }

}
