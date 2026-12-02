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
}