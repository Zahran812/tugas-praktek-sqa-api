package com.dikahadir.api.listeners;

import com.dikahadir.api.config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Writes Allure environment information and test categories before the suite runs.
 *
 * <p>Environment data contains no credentials: only the target URL, environment label and
 * framework versions.</p>
 */
public class SuiteListener implements ISuiteListener {

    private static final Logger LOG = LoggerFactory.getLogger(SuiteListener.class);

    /**
     * Categories keep infrastructure noise separate from genuine contract deviations.
     * The {@code (?s)} flag matters: assertion messages are multi-line.
     */
    private static final String CATEGORIES_JSON = """
            [
              {
                "name": "Security / authorization defect",
                "matchedStatuses": ["failed"],
                "messageRegex": "(?s).*(to be in).*"
              },
              {
                "name": "Input validation / robustness defect",
                "matchedStatuses": ["failed"],
                "messageRegex": "(?s).*(must be rejected with 4xx|must not expose internal detail).*"
              },
              {
                "name": "Environment / infrastructure defect",
                "matchedStatuses": ["failed", "broken"],
                "messageRegex": "(?s).*(502 Bad Gateway|503 Service|504 Gateway|Timeout|timed out|Connection refused|Connection reset|SocketTimeout|Read timed out|UnknownHost|ConnectException).*"
              },
              {
                "name": "Contract deviation (documentation vs live API)",
                "matchedStatuses": ["failed"],
                "messageRegex": "(?s)(?!.*to be in).*(HTTP status for request|JSON field|success flag|message [(]body|body: [(]|error name|assertions failed|not the documented).*"
              }
            ]
            """;

    @Override
    public void onStart(ISuite suite) {
        Path resultsDirectory = resultsDirectory();
        try {
            Files.createDirectories(resultsDirectory);
            Files.writeString(resultsDirectory.resolve("environment.properties"),
                    environmentProperties(), StandardCharsets.UTF_8);
            Files.writeString(resultsDirectory.resolve("categories.json"),
                    CATEGORIES_JSON, StandardCharsets.UTF_8);
            LOG.info("Allure environment metadata written to {}", resultsDirectory.toAbsolutePath());
        } catch (IOException e) {
            LOG.warn("Unable to write Allure metadata: {}", e.toString());
        }
    }

    private Path resultsDirectory() {
        String configured = System.getProperty("allure.results.directory");
        if (configured == null || configured.isBlank()) {
            configured = "target/allure-results";
        }
        return Paths.get(configured);
    }

    private String environmentProperties() {
        StringBuilder builder = new StringBuilder();
        builder.append("Target.Application=HADIR Attendance & HR (SIT API scope)\n");
        builder.append("Target.BaseUrl=").append(ConfigManager.baseUrl()).append('\n');
        builder.append("Target.Environment=").append(ConfigManager.environment().label()).append('\n');
        builder.append("Framework=Java + Maven + Rest Assured + TestNG\n");
        builder.append("Reporting=Allure\n");
        builder.append("Java.Version=").append(System.getProperty("java.version")).append('\n');
        builder.append("Os=").append(System.getProperty("os.name")).append('\n');
        builder.append("Execution.Mode=serial (sequential) with bounded retry for idempotent reads\n");
        return builder.toString();
    }
}
