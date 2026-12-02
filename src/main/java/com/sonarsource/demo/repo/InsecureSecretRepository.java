package com.sonarsource.demo.repo;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InsecureSecretRepository {

  private final JdbcTemplate jdbc;

  public InsecureSecretRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  /** DEMO: Sonar taint — SQL injection via concatenation. */
  public List<Map<String, Object>> findByLabel(String label) {
    String sql =
        "SELECT id, label, payload FROM demo_secrets WHERE label = '" + label + "'";
    return jdbc.queryForList(sql);
  }
}