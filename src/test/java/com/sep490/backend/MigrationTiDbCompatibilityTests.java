package com.sep490.backend;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

class MigrationTiDbCompatibilityTests {

    private static final Pattern ADD_COLUMN_NAME = Pattern.compile(
            "\\bADD\\s+(?:COLUMN\\s+)?`?([a-zA-Z0-9_]+)`?", Pattern.CASE_INSENSITIVE);
    private static final Pattern AFTER_COLUMN_NAME = Pattern.compile(
            "\\bAFTER\\s+`?([a-zA-Z0-9_]+)`?", Pattern.CASE_INSENSITIVE);

    @Test
    void alterTableStatementsDoNotReferenceNewlyAddedColumnInSameStatement() throws Exception {
        Path migrationDir = Path.of("src/main/resources/db/migration");
        List<String> violations = new ArrayList<>();

        try (var paths = Files.list(migrationDir)) {
            for (Path file : paths.filter(p -> p.getFileName().toString().endsWith(".sql")).sorted().toList()) {
                String sql = Files.readString(file).replaceAll("(?m)^\\s*--.*$", "");
                for (String rawStmt : sql.split(";")) {
                    String stmt = rawStmt.trim();
                    if (!stmt.toUpperCase(Locale.ROOT).startsWith("ALTER TABLE")) continue;

                    Set<String> addedCols = new HashSet<>();
                    Matcher addMatcher = ADD_COLUMN_NAME.matcher(stmt);
                    while (addMatcher.find()) {
                        addedCols.add(addMatcher.group(1).toLowerCase(Locale.ROOT));
                    }

                    Matcher afterMatcher = AFTER_COLUMN_NAME.matcher(stmt);
                    while (afterMatcher.find()) {
                        String afterCol = afterMatcher.group(1).toLowerCase(Locale.ROOT);
                        if (addedCols.contains(afterCol)) {
                            violations.add(file.getFileName() + ": ALTER TABLE references newly added column '" + afterCol + "' via AFTER in the same statement");
                        }
                    }
                }
            }
        }

        assertThat(violations).isEmpty();
    }
}
