package io.github.d1nooo.tts.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads the project's {@code .env} file into the Spring Environment.
 *
 * <p>Docker passes the file through {@code env_file} and the start scripts export it, but a bare
 * {@code mvn spring-boot:run} or {@code java -jar} does not. Without this, {@code TTS_WEB_SECRET}
 * silently stays empty, which disables API authentication and used to make the login page accept
 * any password.</p>
 *
 * <p>Values are added as the lowest-precedence property source, so real OS environment variables
 * (and command-line arguments) still win over the file.</p>
 */
public class DotenvEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private static final String PROPERTY_SOURCE_NAME = "dotenv";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Map<String, Object> values = new LinkedHashMap<>();

        // Walk up from the working directory so both `mvn spring-boot:run` inside
        // tts-project/backend and `java -jar` from the repository root find the file.
        Path workingDirectory = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
        for (Path candidate : List.of(
                workingDirectory.resolve("../../.env").normalize(),
                workingDirectory.resolve("../.env").normalize(),
                workingDirectory.resolve(".env").normalize())) {
            if (Files.isRegularFile(candidate)) {
                values.putAll(read(candidate));
            }
        }

        if (values.isEmpty()) {
            return;
        }

        MutablePropertySources sources = environment.getPropertySources();
        if (sources.contains(PROPERTY_SOURCE_NAME)) {
            sources.remove(PROPERTY_SOURCE_NAME);
        }
        sources.addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, values));
    }

    private Map<String, Object> read(Path file) {
        Map<String, Object> values = new LinkedHashMap<>();
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (trimmed.startsWith("export ")) {
                    trimmed = trimmed.substring("export ".length()).trim();
                }
                int separator = trimmed.indexOf('=');
                if (separator <= 0) {
                    continue;
                }
                String key = trimmed.substring(0, separator).trim();
                String value = trimmed.substring(separator + 1).trim();
                if (value.length() >= 2
                        && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                values.put(key, value);
            }
        } catch (IOException ignored) {
            // An unreadable .env must not prevent the application from starting.
        }
        return values;
    }
}
