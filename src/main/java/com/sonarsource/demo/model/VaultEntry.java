package com.sonarsource.demo.model;

public record VaultEntry(long id, String ownerUser, String title, String ciphertext) {}