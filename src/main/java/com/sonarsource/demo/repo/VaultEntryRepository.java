package com.sonarsource.demo.repo;

import com.sonarsource.demo.model.VaultEntry;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VaultEntryRepository {

  private final JdbcTemplate jdbc;

  public VaultEntryRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public List<VaultEntry> findByOwner(String ownerUser) {
    return jdbc.query(
        "SELECT id, owner_user, title, ciphertext FROM vault_entries WHERE owner_user = ?",
        (rs, rowNum) ->
            new VaultEntry(
                rs.getLong("id"),
                rs.getString("owner_user"),
                rs.getString("title"),
                rs.getString("ciphertext")),
        ownerUser);
  }

  public Optional<VaultEntry> findById(long id) {
    List<VaultEntry> rows =
        jdbc.query(
            "SELECT id, owner_user, title, ciphertext FROM vault_entries WHERE id = ?",
            (rs, rowNum) ->
                new VaultEntry(
                    rs.getLong("id"),
                    rs.getString("owner_user"),
                    rs.getString("title"),
                    rs.getString("ciphertext")),
            id);
    return rows.stream().findFirst();
  }
}