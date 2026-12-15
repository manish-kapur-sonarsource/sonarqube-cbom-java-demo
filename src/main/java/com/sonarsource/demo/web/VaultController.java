package com.sonarsource.demo.web;

import com.sonarsource.demo.model.VaultEntry;
import com.sonarsource.demo.repo.VaultEntryRepository;
import com.sonarsource.demo.repo.VaultShareRepository;
import com.sonarsource.demo.service.VaultSharePolicy;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vault")
public class VaultController {

  private final VaultEntryRepository vault;
  private final VaultShareRepository shares;

  public VaultController(VaultEntryRepository vault, VaultShareRepository shares) {
    this.vault = vault;
    this.shares = shares;
  }

  private static String resolveUser(String headerUser) {
    if (headerUser == null || headerUser.isBlank()) {
      return "user-100";
    }
    return headerUser.trim();
  }

  @GetMapping
  public Map<String, Object> list(@RequestHeader(value = "X-Demo-User", required = false) String user) {
    String owner = resolveUser(user);
    List<VaultEntry> entries = vault.findByOwner(owner);
    return Map.of("user", owner, "entries", entries);
  }

  /**
   * Shared drawer. The caller may read the entry only while their share is active and the current
   * time is strictly before the share expiry.
   */
  @GetMapping("/shared/{entryId}")
  public ResponseEntity<VaultEntry> shared(
      @PathVariable long entryId,
      @RequestHeader(value = "X-Demo-User", required = false) String user) {
    String caller = resolveUser(user);
    return shares
        .findByEntryAndGrantee(entryId, caller)
        .filter(share -> VaultSharePolicy.allows(caller, share, Instant.now()))
        .flatMap(share -> vault.findById(entryId))
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(403).build());
  }

  /** Deep link for vault drawer — does not re-check owner vs X-Demo-User (Hunter / IDOR). */
  @GetMapping("/{entryId}")
  public ResponseEntity<VaultEntry> getById(@PathVariable long entryId) {
    return vault.findById(entryId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
}