# SonarQube CBOM Java demo - Crypto Vault

Spring Boot + Maven demo paired with [sonarqube-security-demo](https://github.com/manish-kapur-sonarsource/sonarqube-security-demo) (Node.js). This project targets **Java**, where SonarQube supports **SBOM (SCA)**, **SCA reachability**, **SAST taint**, **weak-crypto / CBOM-oriented analysis**, and **Hunter Agent** (logic flaws).

Search the codebase for `DEMO:` markers. Do not deploy to production. 

## Quick start

```bash
mvn spring-boot:run
# http://127.0.0.1:8080
```

```bash
# Hunter-style IDOR repro
curl -H 'X-Demo-User: user-100' http://127.0.0.1:8080/api/vault/202
```

## Why Java for CBOM + SBOM

| Capability | This repo | SonarQube docs |
|------------|-----------|----------------|
| **SBOM / SCA** | `pom.xml` + Maven lock graph (generated at analysis); `commons-text:1.9` on `/api/vuln/template`; `commons-compress:1.21` on `/api/vuln/dump-archive`; `commons-fileupload:1.4` declared only | [SCA](https://docs.sonarsource.com/sonarqube-cloud/advanced-security/analyzing-projects-for-dependencies-sca) |
| **Reachable CVEs** | **Java: supported** — `TemplateService` calls `commons-text`; `ArchiveInventoryService` calls `DumpArchiveInputStream` | Same SCA doc (reachability ✓ for Java) |
| **CBOM** | `MessageDigest.getInstance("MD5")`, `Cipher.getInstance("DES/ECB/PKCS5Padding")` in `WeakCryptoService` | [What is a CBOM?](https://www.sonarsource.com/resources/library/what-is-a-cbom/) — Java is in planned/EA coverage |
| **Taint** | SQLi, XSS, path traversal, OS command | [Taint analysis](https://www.sonarsource.com/solutions/taint-analysis/) |
| **Secrets** | `config/DemoSecrets.java` | [Secrets](https://docs.sonarsource.com/sonarqube-cloud/analyzing-source-code/languages/secrets) |
| **Hunter Agent** | `VaultController.getById` — list scoped by user, detail by id without owner check (IDOR) | [Hunter Agent](https://docs.sonarsource.com/agent-centric-development-cycle/in-your-long-living-branches-the-code-maintenance-loop/hunter-agent) |

**Note:** CBOM UI in SonarQube Cloud may require **CBOM early access** on your org. Weak crypto rules still apply without CBOM export. Pair this repo with the Node demo to show **npm SBOM without JS CBOM** vs **Java CBOM + Maven SBOM**.

## SonarCloud setup

1. Copy `docs/templates/build-sonar.yml` → `.github/workflows/build.yml` and set `SONAR_TOKEN`.
2. Create project `manish-kapur-sonarsource_sonarqube-cbom-java-demo` on SonarCloud.
3. Local scan after `mvn verify`:

   ```bash
   mvn verify
   npx @sonar/scan
   ```

## Intentional findings map

| Issue | Location | Sonar category |
|-------|----------|----------------|
| SQL injection | `InsecureSecretRepository.findByLabel` | Injection / taint |
| XSS | `VulnerableController.preview` | XSS / taint |
| Path traversal | `VulnerableController.readFile` | Path traversal |
| Command injection | `VulnerableController.ping` | Command injection |
| MD5 / SHA-1 / DES / 3DES / AES static IV | `WeakCryptoService`, `/api/crypto/*` | Weak crypto / **CBOM** |
| TLSv1, RSA-1024, SHA1withRSA, HmacSHA1, DH, Blowfish | `LegacyCryptoInventoryService`, `POST /api/crypto/cbom-inventory-probe` | **CBOM** inventory delta on CI |
| Hardcoded secrets | `DemoSecrets.java`, `demo-leaked.properties` | Secret detection |
| commons-text CVE | `pom.xml` + `TemplateService` | SCA + **reachability** |
| commons-compress CVE-2024-25710 | `pom.xml` + `ArchiveInventoryService` | SCA + **reachability** |
| commons-fileupload CVE-2023-24998, CVE-2025-48976 | `pom.xml` only | SCA, not reachable |
| Vault IDOR | `VaultController.getById` | Hunter — broken access control |

## Maven dependency pin (SCA)

- `org.apache.commons:commons-text:1.9` — known CVEs; reachable via `POST /api/vuln/template` and `TemplateService.renderUserTemplate`.
- `org.apache.commons:commons-compress:1.21` — CVE-2024-25710 (DUMP reader) and CVE-2024-26308 (Pack200). Reachable via `POST /api/vuln/dump-archive` and `ArchiveInventoryService`, which calls `DumpArchiveInputStream`. Pack200 is not called.
- `commons-fileupload:commons-fileupload:1.4` — CVE-2023-24998 and CVE-2025-48976. On the classpath only; no application code references FileUpload.

## Ethics

All credentials are fake. Vulnerabilities are intentional for sales enablement only.
