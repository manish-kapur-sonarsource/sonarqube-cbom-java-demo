package com.sonarsource.demo.service;

import java.io.ByteArrayInputStream;
import org.apache.commons.compress.archivers.dump.DumpArchiveEntry;
import org.apache.commons.compress.archivers.dump.DumpArchiveInputStream;
import org.springframework.stereotype.Service;

/** DEMO: Sonar SCA — commons-compress DUMP reader is on a request path (CVE-2024-25710). */
@Service
public class ArchiveInventoryService {

  public int countDumpEntries(byte[] dumpBytes) throws Exception {
    int count = 0;
    try (DumpArchiveInputStream dump =
        new DumpArchiveInputStream(new ByteArrayInputStream(dumpBytes))) {
      DumpArchiveEntry entry;
      while ((entry = dump.getNextDumpEntry()) != null) {
        count++;
      }
    }
    return count;
  }
}
