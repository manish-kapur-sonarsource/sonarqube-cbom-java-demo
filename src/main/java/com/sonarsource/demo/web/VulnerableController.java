package com.sonarsource.demo.web;

import com.sonarsource.demo.repo.InsecureSecretRepository;
import com.sonarsource.demo.service.ArchiveInventoryService;
import com.sonarsource.demo.service.TemplateService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vuln")
public class VulnerableController {

  private final InsecureSecretRepository secrets;
  private final TemplateService templates;
  private final ArchiveInventoryService archives;
  private final Path fileBase;

  public VulnerableController(
      InsecureSecretRepository secrets,
      TemplateService templates,
      ArchiveInventoryService archives,
      @Value("${demo.files-dir:}") String filesDir)
      throws IOException {
    this.secrets = secrets;
    this.templates = templates;
    this.archives = archives;
    this.fileBase =
        filesDir.isBlank()
            ? Path.of(System.getProperty("user.dir"), "data", "files").toAbsolutePath()
            : Path.of(filesDir).toAbsolutePath();
    Files.createDirectories(this.fileBase);
  }

  @GetMapping("/lookup")
  public List<Map<String, Object>> lookup(@RequestParam String label) {
    return secrets.findByLabel(label);
  }

  @PostMapping("/template")
  public Map<String, String> template(@RequestBody Map<String, String> body) {
    String pattern = body.getOrDefault("pattern", "Hello ${user}");
    String value = body.getOrDefault("value", "world");
    return Map.of("result", templates.renderUserTemplate(pattern, value));
  }

  @PostMapping("/dump-archive")
  public Map<String, Object> dumpArchive(@RequestBody Map<String, String> body) throws Exception {
    String dumpBase64 = body.getOrDefault("dumpBase64", "");
    if (dumpBase64.isBlank()) {
      throw new IllegalArgumentException("dumpBase64 required");
    }
    int entries = archives.countDumpEntries(Base64.getDecoder().decode(dumpBase64));
    return Map.of("entries", entries);
  }

  @GetMapping(value = "/preview", produces = MediaType.TEXT_HTML_VALUE)
  public String preview(@RequestParam(defaultValue = "guest") String msg) {
  // DEMO: Sonar taint — reflected XSS in HTML response
    return "<html><body><div id='x'>" + msg + "</div></body></html>";
  }

  @GetMapping("/file")
  public Map<String, Object> readFile(@RequestParam String name) throws IOException {
  // DEMO: Sonar taint — path traversal
    Path target = fileBase.resolve(name).normalize();
    if (!Files.exists(target)) {
      return Map.of("error", "not found", "path", target.toString());
    }
    return Map.of("path", target.toString(), "content", Files.readString(target));
  }

  @GetMapping("/ping")
  public Map<String, Object> ping(@RequestParam(defaultValue = "127.0.0.1") String host)
      throws IOException, InterruptedException {
  // DEMO: Sonar taint — command injection
    Process process = Runtime.getRuntime().exec(new String[] {"ping", "-c", "1", host});
    process.waitFor();
    String output = new String(process.getInputStream().readAllBytes());
    return Map.of("host", host, "stdout", output);
  }
}