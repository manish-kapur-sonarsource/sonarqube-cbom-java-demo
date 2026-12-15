package com.sonarsource.demo.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.DESedeKeySpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

/** DEMO: Sonar weak cryptography + CBOM-relevant algorithm inventory. */
@Service
public class WeakCryptoService {

  private static final byte[] STATIC_ZERO_IV = new byte[16];

  public String md5Hex(String plaintext) throws Exception {
    MessageDigest digest = MessageDigest.getInstance("MD5");
    byte[] hash = digest.digest(plaintext.getBytes(StandardCharsets.UTF_8));
    StringBuilder sb = new StringBuilder();
    for (byte b : hash) {
      sb.append(String.format("%02x", b));
    }
    return sb.toString();
  }

  // DEMO: Sonar / CBOM — SHA-1 is deprecated for security use
  public String sha1Hex(String plaintext) throws Exception {
    MessageDigest digest = MessageDigest.getInstance("SHA-1");
    byte[] hash = digest.digest(plaintext.getBytes(StandardCharsets.UTF_8));
    StringBuilder sb = new StringBuilder();
    for (byte b : hash) {
      sb.append(String.format("%02x", b));
    }
    return sb.toString();
  }

  public String desEcbEncryptBase64(String plaintext, String key) throws Exception {
    byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
    byte[] trimmed = new byte[8];
    System.arraycopy(keyBytes, 0, trimmed, 0, Math.min(keyBytes.length, 8));
    SecretKeySpec secretKey = new SecretKeySpec(trimmed, "DES");
    Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
    cipher.init(Cipher.ENCRYPT_MODE, secretKey);
    byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
    return Base64.getEncoder().encodeToString(encrypted);
  }

  // DEMO: Sonar / CBOM — 3DES (Triple DES) is considered weak
  public String tripleDesEcbEncryptBase64(String plaintext, String key) throws Exception {
    byte[] keyBytes = new byte[24];
    byte[] raw = key.getBytes(StandardCharsets.UTF_8);
    System.arraycopy(raw, 0, keyBytes, 0, Math.min(raw.length, 24));
    SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "DESede");
    Cipher cipher = Cipher.getInstance("DESede/ECB/PKCS5Padding");
    cipher.init(Cipher.ENCRYPT_MODE, secretKey);
    return Base64.getEncoder().encodeToString(
        cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));
  }

  // DEMO: Sonar / CBOM — RC4 is a broken stream cipher
  public String rc4EncryptBase64(String plaintext, String key) throws Exception {
    SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "RC4");
    Cipher cipher = Cipher.getInstance("RC4");
    cipher.init(Cipher.ENCRYPT_MODE, secretKey);
    return Base64.getEncoder().encodeToString(
        cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));
  }

  // DEMO: Sonar — AES-CBC with hard-coded static IV (not random per message)
  public String aesCbcStaticIvEncryptBase64(String plaintext, String key) throws Exception {
    byte[] keyBytes = new byte[16];
    byte[] raw = key.getBytes(StandardCharsets.UTF_8);
    System.arraycopy(raw, 0, keyBytes, 0, Math.min(raw.length, 16));
    SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
    Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
    cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(STATIC_ZERO_IV));
    return Base64.getEncoder().encodeToString(
        cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));
  }

  // DEMO: Sonar — short DES key generated without secure parameters
  @SuppressWarnings("unused")
  public String generateShortDesKeyBase64() throws Exception {
    KeyGenerator generator = KeyGenerator.getInstance("DES");
    generator.init(56, new SecureRandom());
    SecretKey key = generator.generateKey();
    return Base64.getEncoder().encodeToString(key.getEncoded());
  }
}