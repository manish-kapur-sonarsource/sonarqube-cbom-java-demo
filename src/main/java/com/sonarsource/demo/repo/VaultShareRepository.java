package com.sonarsource.demo.repo;

import com.sonarsource.demo.model.VaultShare;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VaultShareRepository {

  private final JdbcTemplate jdbc;

  public VaultShareRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public Optional<VaultShare> findByEntryAndGrantee(long entryId, String grantee) {
    List<VaultShare> rows =
        jdbc.query(
            """
            SELECT entry_id, grantee, active, expires_at
            FROM vault_shares
            WHERE entry_id = ? AND grantee = ?
            """,
            (rs, rowNum) ->
                new VaultShare(
                    rs.getLong("entry_id"),
                    rs.getString("grantee"),
                    rs.getBoolean("active"),
                    rs.getTimestamp("expires_at").toInstant()),
            entryId,
            grantee);
    return rows.stream().findFirst();
  }
}
