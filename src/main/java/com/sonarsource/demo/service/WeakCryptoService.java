package com.sonarsource.demo.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

/** DEMO: Sonar weak cryptography + CBOM-relevant algorithm inventory (MD5, DES/ECB). */
@Service
public class WeakCryptoService {

  public String md5Hex(String plaintext) throws Exception {
    MessageDigest digest = MessageDigest.getInstance("MD5");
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
  // DEMO: Sonar / CBOM — insecure DES in ECB mode
    Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
    cipher.init(Cipher.ENCRYPT_MODE, secretKey);
    byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
    return Base64.getEncoder().encodeToString(encrypted);
  }
}