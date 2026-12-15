package com.sonarsource.demo.model;

import java.time.Instant;

public record VaultShare(long entryId, String grantee, boolean active, Instant expiresAt) {}
