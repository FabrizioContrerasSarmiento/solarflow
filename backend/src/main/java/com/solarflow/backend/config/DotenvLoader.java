package com.solarflow.backend.config;

import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DotenvLoader {

    private static final Map<String, Object> loadedProperties = new ConcurrentHashMap<>();

    public static void loadEnv() {
        loadedProperties.clear();
        String userDir = System.getProperty("user.dir");
        List<Path> candidatePaths = new LinkedHashSet<Path>() {{
            add(Paths.get("backend", ".env"));
            add(Paths.get(".env"));
            add(Paths.get("..", ".env"));
            add(Paths.get("..", "backend", ".env"));
            if (userDir != null && !userDir.isBlank()) {
                add(Paths.get(userDir, ".env"));
                add(Paths.get(userDir, "backend", ".env"));
                add(Paths.get(userDir, "..", ".env"));
                add(Paths.get(userDir, "..", "backend", ".env"));
            }
        }}.stream().toList();

        boolean anyFileFound = false;
        List<String> loadedFilePaths = new ArrayList<>();

        for (Path path : candidatePaths) {
            try {
                File file = path.toFile().getCanonicalFile();
                if (file.exists() && file.isFile()) {
                    anyFileFound = true;
                    String absPath = file.getAbsolutePath();
                    if (!loadedFilePaths.contains(absPath)) {
                        loadedFilePaths.add(absPath);
                        parseAndLoadFile(file);
                    }
                }
            } catch (Exception ignored) {
            }
        }

        System.out.println("[ENV DEBUG] .env file found: " + anyFileFound + (anyFileFound ? " " + loadedFilePaths : ""));

        // Scan OS Environment Variables as fallback/override (case-insensitive match for OPENROUTER_API_KEY)
        try {
            for (Map.Entry<String, String> entry : System.getenv().entrySet()) {
                String envKey = entry.getKey();
                String envVal = entry.getValue();
                if (envVal != null && !envVal.trim().isEmpty()) {
                    String cleanKey = envKey.replaceAll("^[\\ufeff\\ufffe\\u200b\\s]+", "").trim();
                    if (cleanKey.equalsIgnoreCase("OPENROUTER_API_KEY") || cleanKey.equalsIgnoreCase("openrouter.api-key") || cleanKey.equalsIgnoreCase("openrouter_api_key")) {
                        String val = envVal.trim();
                        registerProperty("OPENROUTER_API_KEY", val);
                        registerProperty("openrouter.api-key", val);
                        registerProperty("openrouter_api_key", val);
                    } else {
                        registerProperty(cleanKey, envVal.trim());
                    }
                }
            }
        } catch (Exception ignored) {
        }

        String openRouterProp = System.getProperty("OPENROUTER_API_KEY");
        if (openRouterProp == null || openRouterProp.trim().isEmpty()) {
            openRouterProp = System.getProperty("openrouter.api-key");
        }

        boolean loaded = openRouterProp != null && !openRouterProp.trim().isEmpty();
        int len = loaded ? openRouterProp.trim().length() : 0;

        System.out.println("[ENV DEBUG] OPENROUTER_API_KEY property loaded: " + loaded);
        System.out.println("[ENV DEBUG] OPENROUTER_API_KEY length: " + len);
    }

    private static void parseAndLoadFile(File file) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.replaceAll("^[\\ufeff\\ufffe\\u200b\\s]+", "");
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int eqIdx = trimmed.indexOf('=');
                if (eqIdx > 0) {
                    String key = trimmed.substring(0, eqIdx).replaceAll("^[\\ufeff\\ufffe\\u200b\\s]+", "").trim();
                    String value = trimmed.substring(eqIdx + 1).trim();

                    if (!value.startsWith("\"") && !value.startsWith("'")) {
                        int commentIdx = value.indexOf('#');
                        if (commentIdx >= 0) {
                            value = value.substring(0, commentIdx).trim();
                        }
                    }

                    if ((value.startsWith("\"") && value.endsWith("\"")) ||
                            (value.startsWith("'") && value.endsWith("'"))) {
                        if (value.length() >= 2) {
                            value = value.substring(1, value.length() - 1);
                        }
                    }

                    if (!value.isEmpty()) {
                        registerProperty(key, value);
                        if (key.equalsIgnoreCase("OPENROUTER_API_KEY") || key.equalsIgnoreCase("openrouter.api-key") || key.equalsIgnoreCase("openrouter_api_key")) {
                            registerProperty("OPENROUTER_API_KEY", value);
                            registerProperty("openrouter.api-key", value);
                            registerProperty("openrouter_api_key", value);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[ENV DEBUG] Error reading env file " + file.getAbsolutePath() + ": " + e.getMessage());
        }
    }

    private static void registerProperty(String key, String value) {
        if (key == null || value == null) return;
        System.setProperty(key, value);
        loadedProperties.put(key, value);

        String dotKey = key.toLowerCase().replace('_', '.');
        System.setProperty(dotKey, value);
        loadedProperties.put(dotKey, value);

        String upperKey = key.toUpperCase().replace('.', '_');
        System.setProperty(upperKey, value);
        loadedProperties.put(upperKey, value);
    }

    public static void injectIntoEnvironment(ConfigurableEnvironment environment) {
        if (!loadedProperties.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource("dotenvProperties", loadedProperties));
        }
    }
}
