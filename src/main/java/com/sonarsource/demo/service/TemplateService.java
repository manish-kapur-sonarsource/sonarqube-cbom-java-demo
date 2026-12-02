package com.sonarsource.demo.service;

import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Service;

/** Uses commons-text on a request-driven code path for SCA reachability. */
@Service
public class TemplateService {

  public String renderUserTemplate(String template, String userValue) {
    return StringSubstitutor.replace(template, java.util.Map.of("user", userValue));
  }
}