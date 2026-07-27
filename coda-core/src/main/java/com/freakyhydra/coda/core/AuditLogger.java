package com.freakyhydra.coda.core;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class AuditLogger {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z")
            .withZone(ZoneId.of("UTC"));

    private final Path auditDir;
    private final String moduleName;

    public AuditLogger(Path auditDir, String moduleName) {
        this.auditDir = auditDir.resolve(moduleName);
        this.moduleName = moduleName;
    }

    public void log(String action, String target, String source, String details) {
        try {
            Path logFile = auditDir.resolve("audit.log");
            if (!java.nio.file.Files.exists(auditDir)) {
                java.nio.file.Files.createDirectories(auditDir);
            }

            String timestamp = FORMATTER.format(Instant.now());
            String entry = String.format("[%s] [%s] action=%s target=%s source=%s details=%s%n",
                    timestamp, moduleName, escape(action), escape(target), escape(source), escape(details));

            java.nio.file.Files.writeString(logFile, entry, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Coda AuditLogger failed to write: " + e.getMessage());
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace(" ", "_").replace("\n", "\\n");
    }
}
