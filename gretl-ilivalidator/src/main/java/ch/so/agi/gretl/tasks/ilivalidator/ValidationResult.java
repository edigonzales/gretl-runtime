package ch.so.agi.gretl.tasks.ilivalidator;

import java.nio.file.Path;
import java.util.List;

/** Successful local INTERLIS validation. */
public record ValidationResult(List<Path> files, Path reportFile, long warnings) {
    public Path file() {
        return files.size() == 1 ? files.getFirst() : null;
    }

    public ValidationResult {
        files = List.copyOf(files);
        if (files.isEmpty()) throw new IllegalArgumentException("files must not be empty");
        java.util.Objects.requireNonNull(reportFile, "reportFile");
        if (warnings < 0) {
            throw new IllegalArgumentException("warnings must not be negative");
        }
    }
}
