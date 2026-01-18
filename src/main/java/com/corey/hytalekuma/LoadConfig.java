package com.corey.hytalekuma;

import com.hypixel.hytale.logger.HytaleLogger;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

public class LoadConfig {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static final String CONFIG_FILE_NAME = "config";

    private final Path configPath;

    private String endpoint;
    private long intervalSeconds;
    private boolean silentSuccession;

    // defaults
    private static final String DEFAULT_ENDPOINT = "https://hytale.com/your-endpoint";
    private static final long DEFAULT_INTERVAL = 60L;
    private static final boolean DEFAULT_SILENTSUCCESSION = false;

    public LoadConfig(Path dataDirectory) {
        this.configPath = dataDirectory.resolve(CONFIG_FILE_NAME);
        ensureConfigExists();
        loadConfig();
    }

    private void ensureConfigExists() {
        try {
            if (!Files.exists(configPath)) {
                if (!Files.exists(configPath.getParent())) {
                    Files.createDirectories(configPath.getParent());
                }

                String defaultContent = ""
                        + "# https://github.com/corey-truscott/HytaleKuma\n"
                        + "# endpoint: url to send get requests to\n"
                        + "# interval: how often to send requests in seconds\n"
                        + "# silentSuccession: disables output of sucessful get "
                        + "requests, useful for reducing console spam\n"
                        + "endpoint=" + DEFAULT_ENDPOINT + "\n"
                        + "interval=" + DEFAULT_INTERVAL + "\n"
                        + "silentSuccession=" + DEFAULT_SILENTSUCCESSION + "\n";

                Files.writeString(configPath, defaultContent,
                        StandardOpenOption.CREATE);
                LOGGER.atInfo().log("Created default config at %s", configPath);
            }
        } catch (IOException e) {
            LOGGER.atSevere().log("Failed to create default config file", e);
        }
    }

    private void loadConfig() {
        try {
            Properties props = new Properties();
            props.load(Files.newInputStream(configPath));

            this.endpoint = props.getProperty("endpoint", DEFAULT_ENDPOINT);
            String intervalStr = props.getProperty("interval", String.valueOf(DEFAULT_INTERVAL));
            try {
                long interval = Long.parseLong(intervalStr);
                this.intervalSeconds = interval > 0 ? interval : DEFAULT_INTERVAL;
            } catch (NumberFormatException e) {
                LOGGER.atWarning().log("Invalid interval", DEFAULT_INTERVAL);
                this.intervalSeconds = DEFAULT_INTERVAL;
            }

            String silentStr = props.getProperty(
                    "silentSuccession", String.valueOf(DEFAULT_SILENTSUCCESSION));
            this.silentSuccession = Boolean.parseBoolean(silentStr);

            LOGGER.atInfo().log(
                    "Config loaded: endpoint=%s, interval=%d, silentSuccession=%b",
                    endpoint, intervalSeconds, silentSuccession);

        } catch (IOException e) {
            LOGGER.atSevere().log("Failed to load config file, using defaults", e);
            this.endpoint = DEFAULT_ENDPOINT;
            this.intervalSeconds = DEFAULT_INTERVAL;
        }
    }

    // getters
    public String getEndpoint() {
        return endpoint;
    }

    public long getIntervalSeconds() {
        return intervalSeconds;
    }

    public boolean isSilentSuccession() {
        return silentSuccession;
    }
}
