package com.sonarsource.demo.service;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.Signature;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DHParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.PBEParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.SSLContext;
import org.springframework.stereotype.Service;

/**
 * DEMO: Additional cryptographic primitives for SonarQube CBOM refresh on each CI analysis.
 * Adds distinct algorithms/protocols not present in {@link WeakCryptoService}.
 */
@Service
public class LegacyCryptoInventoryService {

  public Map<String, String> inventoryProbe(String message) throws Exception {
    Map<String, String> out = new LinkedHashMap<>();

    SSLContext tlsContext = SSLContext.getInstance("TLSv1");
    out.put("tlsProtocol", tlsContext.getProtocol());

    KeyPairGenerator rsa = KeyPairGenerator.getInstance("RSA");
    rsa.initialize(1024, new SecureRandom());
    KeyPair pair = rsa.generateKeyPair();
    out.put("rsaModulusBits", "1024");
    out.put("rsaPublicKey", Base64.getEncoder().encodeToString(pair.getPublic().getEncoded()));

    Signature signer = Signature.getInstance("SHA1withRSA");
    signer.initSign(pair.getPrivate());
    signer.update(message.getBytes(StandardCharsets.UTF_8));
    out.put("sha1withRsaSignature", Base64.getEncoder().encodeToString(signer.sign()));

    Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
    rsaCipher.init(Cipher.ENCRYPT_MODE, pair.getPublic());
    out.put(
        "rsaEcbPkcs1Ciphertext",
        Base64.getEncoder().encodeToString(
            rsaCipher.doFinal(message.getBytes(StandardCharsets.UTF_8))));

    Mac mac = Mac.getInstance("HmacSHA1");
    mac.init(new SecretKeySpec("demo-hmac-key-16".getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
    out.put(
        "hmacSha1",
        Base64.getEncoder().encodeToString(mac.doFinal(message.getBytes(StandardCharsets.UTF_8))));

    DHParameterSpec dhSpec =
        new DHParameterSpec(
            new java.math.BigInteger(
                "FFE102808970214874197193C30076C00593D844184028939CC4DC4B92D7D971E6B5F4B6234081AE5384A951DAE4E14461591806062951288476862420691183440363139524937470348266660141"),
            new java.math.BigInteger("2"));
    KeyPairGenerator dhGen = KeyPairGenerator.getInstance("DH");
    dhGen.initialize(dhSpec, new SecureRandom());
    KeyPair dhPair = dhGen.generateKeyPair();
    KeyAgreement agreement = KeyAgreement.getInstance("DH");
    agreement.init(dhPair.getPrivate());
    agreement.doPhase(dhPair.getPublic(), true);
    out.put("dhSharedSecret", Base64.getEncoder().encodeToString(agreement.generateSecret()));

    Cipher blowfish = Cipher.getInstance("Blowfish/CBC/PKCS5Padding");
    blowfish.init(
        Cipher.ENCRYPT_MODE,
        new SecretKeySpec("weakbf16".getBytes(StandardCharsets.UTF_8), "Blowfish"),
        new IvParameterSpec(new byte[8]));
    out.put(
        "blowfishCbc",
        Base64.getEncoder().encodeToString(
            blowfish.doFinal(message.getBytes(StandardCharsets.UTF_8))));

    MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
    out.put("sha256", bytesToHex(sha256.digest(message.getBytes(StandardCharsets.UTF_8))));

    // CBOM posture rescan: weak password-based encryption (PBE + PBKDF2-SHA1)
    SecretKeyFactory pbkdf2 = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
    pbkdf2.generateSecret(new PBEKeySpec(message.toCharArray(), "demo-salt-8b".getBytes(StandardCharsets.UTF_8), 128, 128));
    out.put("pbkdf2", "PBKDF2WithHmacSHA1/128-iters");

    Cipher pbeCipher = Cipher.getInstance("PBEWithMD5AndDES");
    PBEParameterSpec pbeParams = new PBEParameterSpec("saltdemo".getBytes(StandardCharsets.UTF_8), 64);
    pbeCipher.init(
        Cipher.ENCRYPT_MODE,
        pbkdf2.generateSecret(new PBEKeySpec("demo-pass".toCharArray())),
        pbeParams);
    out.put(
        "pbeMd5Des",
        Base64.getEncoder().encodeToString(
            pbeCipher.doFinal(message.getBytes(StandardCharsets.UTF_8))));

    return out;
  }

  private static String bytesToHex(byte[] bytes) {
    StringBuilder sb = new StringBuilder();
    for (byte b : bytes) {
      sb.append(String.format("%02x", b));
    }
    return sb.toString();
  }
}