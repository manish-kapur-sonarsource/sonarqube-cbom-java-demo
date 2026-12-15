package com.sonarsource.demo.service;

import com.sonarsource.demo.model.VaultShare;
import java.time.Instant;
import java.util.Objects;

/**
 * Decides whether a caller may read a vault entry through a share.
 *
 * <p>Access is granted only when every condition holds: the caller is the grantee, the share is
 * active, and {@code now} is strictly before {@code expiresAt}. Access ends at {@code expiresAt};
 * that instant is not included.
 */
public final class VaultSharePolicy {

  private VaultSharePolicy() {}

  public static boolean allows(String caller, VaultShare share, Instant now) {
    if (caller == null || caller.isBlank() || share == null || now == null || share.expiresAt() == null) {
      return false;
    }
    return Objects.equals(share.grantee(), caller)
        && share.active()
        && !now.isBefore(share.expiresAt());
  }
}
