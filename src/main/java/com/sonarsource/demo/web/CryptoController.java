package com.sonarsource.demo.web;

import com.sonarsource.demo.service.WeakCryptoService;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/crypto")
public class CryptoController {

  private final WeakCryptoService crypto;

  public CryptoController(WeakCryptoService crypto) {
    this.crypto = crypto;
  }

  @PostMapping("/hash")
  public Map<String, String> hash(@RequestBody Map<String, String> body) throws Exception {
    String text = body.getOrDefault("text", "");
    if (text.isBlank()) {
      throw new IllegalArgumentException("text required");
    }
    return Map.of("algorithm", "MD5", "digest", crypto.md5Hex(text));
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
}