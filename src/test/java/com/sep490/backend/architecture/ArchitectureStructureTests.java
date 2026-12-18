package com.sep490.backend.architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử ràng buộc kiến trúc package của mã nguồn production.
 * Loại kiểm thử: Architecture Test; kiểm tra vị trí file, phụ thuộc và các nhánh Learning.
 */
class ArchitectureStructureTests {
    private static final String BASE_PACKAGE = "com.sep490.backend";
    private static final Path SOURCE_ROOT = Path.of("src/main/java/com/sep490/backend");
    private static final Set<String> MODULES = Set.of(
            "admin", "ai", "auth", "culture", "explore", "learning", "vocabulary");
    private static final Map<String, Set<String>> LEARNING_SLICES = Map.of(
            "authoring", Set.of("controller", "dto", "service"),
            "course", Set.of("controller", "dto", "entity", "enums", "mapper", "model", "repository", "service"),
            "grammar", Set.of("controller", "service"),
            "importing", Set.of("controller", "dto", "enums", "exception", "parser", "repository", "service", "validator"),
            "lesson", Set.of("controller", "dto", "entity", "enums", "mapper", "model", "repository", "service"),
            "path", Set.of("controller", "dto", "service"),
            "progress", Set.of("controller", "dto", "entity", "event", "model", "port", "repository", "scheduler", "service", "util"),
            "quiz", Set.of("controller", "service"),
            "shared", Set.of("config", "dto", "interceptor", "repository", "util"));
    private static final Pattern PACKAGE = Pattern.compile("(?m)^package\\s+([\\w.]+)\\s*;");
    private static final Pattern MODULE_IMPORT = Pattern.compile(
            "(?m)^import\\s+(?:static\\s+)?com\\.sep490\\.backend\\.modules\\.([^.]+)[.;]");

    // Trường hợp: Quét toàn bộ file Java production theo cấu trúc package by feature.
    // Mong đợi: Package khai báo đúng thư mục và chỉ có module, tầng gốc được phép.
    @Test
    void productionSourcesFollowPackageByFeatureLayout() throws IOException {
        List<String> violations = new ArrayList<>();

        for (Path source : productionSources()) {
            Path relative = SOURCE_ROOT.relativize(source);
            String expectedPackage = BASE_PACKAGE;
            if (relative.getParent() != null) {
                expectedPackage += "." + relative.getParent().toString().replace('\\', '.').replace('/', '.');
            }

            String content = Files.readString(source);
            var packageMatcher = PACKAGE.matcher(content);
            if (!packageMatcher.find() || !expectedPackage.equals(packageMatcher.group(1))) {
                violations.add(relative + " must declare package " + expectedPackage);
            }

            if (relative.getNameCount() == 1) {
                if (!"BackendApplication.java".equals(relative.toString())) {
                    violations.add(relative + " is not an allowed root class");
                }
                continue;
            }

            String topLevel = relative.getName(0).toString();
            if (!Set.of("common", "modules", "seed").contains(topLevel)) {
                violations.add(relative + " uses a legacy package-by-layer directory");
            } else if ("modules".equals(topLevel)
                    && (relative.getNameCount() < 3 || !MODULES.contains(relative.getName(1).toString()))) {
                violations.add(relative + " is not owned by a known feature module");
            }
        }

        assertTrue(violations.isEmpty(), String.join(System.lineSeparator(), violations));
    }

    // Trường hợp: Mã trong common có thể import từ các module tính năng.
    // Mong đợi: Không phát hiện import module tính năng từ common.
    @Test
    void commonDoesNotDependOnFeatureModules() throws IOException {
        List<String> violations = new ArrayList<>();
        for (Path source : productionSources()) {
            Path relative = SOURCE_ROOT.relativize(source);
            if (relative.getNameCount() > 1 && "common".equals(relative.getName(0).toString())) {
                var matcher = MODULE_IMPORT.matcher(Files.readString(source));
                if (matcher.find()) {
                    violations.add(relative + " imports module " + matcher.group(1));
                }
            }
        }
        assertTrue(violations.isEmpty(), String.join(System.lineSeparator(), violations));
    }

    // Trường hợp: File Learning thuộc các capability và tầng đã khai báo.
    // Mong đợi: Không có capability lạ hoặc tầng sai vị trí.
    @Test
    void learningUsesCapabilityFirstPackages() throws IOException {
        List<String> violations = new ArrayList<>();

        for (Path source : productionSources()) {
            Path relative = SOURCE_ROOT.relativize(source);
            if (relative.getNameCount() < 3
                    || !"modules".equals(relative.getName(0).toString())
                    || !"learning".equals(relative.getName(1).toString())) {
                continue;
            }

            if (relative.getNameCount() < 5) {
                violations.add(relative + " must belong to a learning capability and layer");
                continue;
            }

            String capability = relative.getName(2).toString();
            String layer = relative.getName(3).toString();
            Set<String> allowedLayers = LEARNING_SLICES.get(capability);
            if (allowedLayers == null) {
                violations.add(relative + " uses unknown learning capability " + capability);
            } else if (!allowedLayers.contains(layer)) {
                violations.add(relative + " uses invalid layer " + layer + " for " + capability);
            }
        }

        assertTrue(violations.isEmpty(), String.join(System.lineSeparator(), violations));
    }

    // Trường hợp: Các module tính năng import lẫn nhau.
    // Mong đợi: Đồ thị phụ thuộc không tạo chu trình.
    @Test
    void featureModuleDependenciesAreAcyclic() throws IOException {
        Map<String, Set<String>> dependencies = new HashMap<>();
        MODULES.forEach(module -> dependencies.put(module, new HashSet<>()));

        for (Path source : productionSources()) {
            Path relative = SOURCE_ROOT.relativize(source);
            if (relative.getNameCount() < 3 || !"modules".equals(relative.getName(0).toString())) {
                continue;
            }
            String owner = relative.getName(1).toString();
            var matcher = MODULE_IMPORT.matcher(Files.readString(source));
            while (matcher.find()) {
                String dependency = matcher.group(1);
                if (!owner.equals(dependency)) {
                    dependencies.get(owner).add(dependency);
                }
            }
        }

        Map<String, Integer> incoming = new HashMap<>();
        MODULES.forEach(module -> incoming.put(module, 0));
        dependencies.values().forEach(targets -> targets.forEach(
                target -> incoming.computeIfPresent(target, (ignored, count) -> count + 1)));

        var ready = new ArrayDeque<String>();
        incoming.forEach((module, count) -> {
            if (count == 0) {
                ready.add(module);
            }
        });

        int visited = 0;
        while (!ready.isEmpty()) {
            String module = ready.remove();
            visited++;
            for (String dependency : dependencies.get(module)) {
                int remaining = incoming.computeIfPresent(dependency, (ignored, count) -> count - 1);
                if (remaining == 0) {
                    ready.add(dependency);
                }
            }
        }

        assertEquals(MODULES.size(), visited, "Feature dependency cycle: " + dependencies);
    }

    private static List<Path> productionSources() throws IOException {
        try (Stream<Path> paths = Files.walk(SOURCE_ROOT)) {
            return paths.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        }
    }
}
