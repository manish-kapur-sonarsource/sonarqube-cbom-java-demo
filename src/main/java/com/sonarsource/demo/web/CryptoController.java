package com.sonarsource.demo.web;

import com.sonarsource.demo.config.DemoSecrets;
import com.sonarsource.demo.service.LegacyCryptoInventoryService;
import com.sonarsource.demo.service.WeakCryptoService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/crypto")
public class CryptoController {

  private final WeakCryptoService crypto;
  private final LegacyCryptoInventoryService legacyCrypto;

  public CryptoController(WeakCryptoService crypto, LegacyCryptoInventoryService legacyCrypto) {
    this.crypto = crypto;
    this.legacyCrypto = legacyCrypto;
  }

  @GetMapping("/config-leak")
  public Map<String, String> configLeak() {
    return Map.of(
        "dbPasswordPrefix",
        DemoSecrets.LEGACY_DB_PASSWORD.substring(0, 6),
        "patPrefix",
        DemoSecrets.GITHUB_PAT_DEMO.substring(0, 8));
  }

  @PostMapping("/hash")
  public Map<String, String> hash(@RequestBody Map<String, String> body) throws Exception {
    String text = body.getOrDefault("text", "");
    if (text.isBlank()) {
      throw new IllegalArgumentException("text required");
    }
    return Map.of("algorithm", "MD5", "digest", crypto.md5Hex(text));
  }

  @PostMapping("/hash-sha1")
  public Map<String, String> hashSha1(@RequestBody Map<String, String> body) throws Exception {
    String text = body.getOrDefault("text", "");
    if (text.isBlank()) {
      throw new IllegalArgumentException("text required");
    }
    return Map.of("algorithm", "SHA-1", "digest", crypto.sha1Hex(text));
  }

  @PostMapping("/encrypt")
  public Map<String, String> encrypt(@RequestBody Map<String, String> body) throws Exception {
    String text = body.getOrDefault("text", "");
    String key = body.getOrDefault("key", "");
    if (text.isBlank() || key.isBlank()) {
      throw new IllegalArgumentException("text and key required");
    }
    return Map.of("mode", "DES/ECB", "ciphertext", crypto.desEcbEncryptBase64(text, key));
  }

  @PostMapping("/encrypt-3des")
  public Map<String, String> encrypt3Des(@RequestBody Map<String, String> body) throws Exception {
    String text = body.getOrDefault("text", "");
    String key = body.getOrDefault("key", "demo-3des-key-24-bytes!!");
    if (text.isBlank()) {
      throw new IllegalArgumentException("text required");
    }
    return Map.of(
        "mode",
        "DESede/ECB",
        "ciphertext",
        crypto.tripleDesEcbEncryptBase64(text, key));
  }

  @PostMapping("/cbom-inventory-probe")
  public Map<String, String> cbomInventoryProbe(@RequestBody Map<String, String> body)
      throws Exception {
    String message = body.getOrDefault("message", "cbom-ci-refresh-demo");
    if (message.isBlank()) {
      throw new IllegalArgumentException("message required");
    }
    return legacyCrypto.inventoryProbe(message);
  }

  @PostMapping("/encrypt-rc4")
  public Map<String, String> encryptRc4(@RequestBody Map<String, String> body) throws Exception {
    String text = body.getOrDefault("text", "");
    String key = body.getOrDefault("key", "demo-rc4-key");
    if (text.isBlank()) {
      throw new IllegalArgumentException("text required");
    }
    return Map.of("mode", "RC4", "ciphertext", crypto.rc4EncryptBase64(text, key));
  }

  @PostMapping("/encrypt-aes-cbc-static-iv")
  public Map<String, String> encryptAesStaticIv(@RequestBody Map<String, String> body)
      throws Exception {
    String text = body.getOrDefault("text", "");
    String key = body.getOrDefault("key", "demo-aes-key-16b");
    if (text.isBlank()) {
      throw new IllegalArgumentException("text required");
    }
    return Map.of(
        "mode",
        "AES/CBC/static-iv",
        "ciphertext",
        crypto.aesCbcStaticIvEncryptBase64(text, key));
  }
}