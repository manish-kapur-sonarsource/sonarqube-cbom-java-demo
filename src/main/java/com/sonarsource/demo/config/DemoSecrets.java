package com.sonarsource.demo.config;

import org.springframework.stereotype.Component;

/**
 * DEMO: Sonar secrets — synthetic high-entropy placeholders only.
 */
@Component
public class DemoSecrets {

  public static final String AWS_ACCESS_KEY_ID = "AKIA4DEMO9K7X2VPL8WQ";

  public static final String AWS_SECRET_ACCESS_KEY =
      "wJalrXUtnFEMI/K7MDENG/bPxRfiCYDEMOKEY9qF8vW2";

  public static final String PAYMENT_GATEWAY_API_KEY =
      "pgw_demo_xK9m2nQ7vR4pL8hT3wY1cF5jG0zN8eU6bJ3aH7dM";

  public static final String SONAR_TOKEN_DEMO =
      "squ_8f3a9c2e1b4d7f6a0e5c8b3d2a1f9e7c6b5a4d3";

  // DEMO: Sonar secret — GitHub PAT shape (synthetic, not issued by GitHub)
  public static final String GITHUB_PAT_DEMO =
      "ghp_DEMO8fK2mQ9vR7pL4nX6hT3wY1cF5jG0zN8eU6bJ2aH9dM1cV";

  // DEMO: Sonar secret — JDBC credentials embedded in source (anti-pattern)
  public static final String LEGACY_DB_PASSWORD = "Pg9kLm2nQ7vR4pL8hT3wY1cF5jG0zN8eU6bJ";

  // DEMO: Sonar secret — private signing material (fake PEM body, high entropy)
  public static final String VAULT_SIGNING_PRIVATE_KEY_PEM =
      """
      -----BEGIN PRIVATE KEY-----
      DEMOBASE64MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC7xK9m2nQ7vR4p
      L8hT3wY1cF5jG0zN8eU6bJ3aH7dM1cV0wX2yZ5nP8qR9sT4uV7wA1bC3dE6fG0hI2jK5lM
      8nO1pQ4rS7tU0vW3xY6zA9bD2eF5gH8iJ1kL4mN7oP0qR3sT6uV9wX2yZ5nP8qR9sT4uV7w
      -----END PRIVATE KEY-----
      """;
}