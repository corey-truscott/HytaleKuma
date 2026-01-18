package com.corey.hytalekuma;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.*;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class HytaleKuma extends JavaPlugin {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private ScheduledExecutorService scheduler;
    private HttpClient httpClient;

    public HytaleKuma(JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("HytaleKuma loaded version %s", this.getName(),
                this.getManifest().getVersion().toString());
    }

    private LoadConfig config;

    private WatchService watchService;
    private Thread watchThread;

    @Override
    protected void setup() {
        this.getCommandRegistry().registerCommand(new GetVersion(
                this.getName(), this.getManifest().getVersion().toString()));

        // loading config
        this.config = new LoadConfig(this.getDataDirectory());

        // init http client with initial delay of 10 seconds
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

        this.scheduler = Executors.newSingleThreadScheduledExecutor();

        long interval = config.getIntervalSeconds();
        this.scheduler.scheduleAtFixedRate(this::sendGetRequest, 10, interval,
                TimeUnit.SECONDS);

        LOGGER.atInfo().log("Scheduler started: endpoint=%s, interval=%d seconds",
                config.getEndpoint(), interval);

        startConfigWatcher();
    }

    private void startConfigWatcher() {
        Path configFile = this.getDataDirectory().resolve("config");

        try {
            this.watchService = FileSystems.getDefault().newWatchService();
            Path parentDir = configFile.getParent();
            if (parentDir == null)
                return;

            parentDir.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);

            // watcher thread
            watchThread = new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        WatchKey key = watchService.take(); // blocks until file changes
                        for (WatchEvent<?> event : key.pollEvents()) {
                            Path changed = (Path) event.context();
                            if (changed.equals(configFile.getFileName())) {
                                LOGGER.atInfo().log("Config changed, reloading...");
                                reloadConfig();
                            }
                        }
                        key.reset();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } catch (Exception e) {
                        LOGGER.atWarning().log("Error watching config", e);
                    }
                }
            }, "Config-Watcher");

            watchThread.setDaemon(true);
            watchThread.start();

        } catch (IOException e) {
            LOGGER.atWarning().log("Failed to start config watcher", e);
        }
    }

    private void reloadConfig() {
        try {
            LoadConfig newConfig = new LoadConfig(this.getDataDirectory());
            this.config = newConfig;

            // reschedule get requests
            if (scheduler != null) {
                scheduler.shutdownNow();
            }
            scheduler = Executors.newSingleThreadScheduledExecutor();
            scheduler.scheduleAtFixedRate(this::sendGetRequest, 0,
                    config.getIntervalSeconds(),
                    TimeUnit.SECONDS);

            LOGGER.atInfo().log("Reloaded config: endpoint=%s, interval=%d",
                    config.getEndpoint(), config.getIntervalSeconds());

        } catch (Exception e) {
            LOGGER.atWarning().log("Failed to reload config", e);
        }
    }

    private void sendGetRequest() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(config.getEndpoint()))
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (!config.isSilentSuccession()) {
                            String body = response.body();

                            // remove line breaks and trim trailing whitespace
                            body = body.replaceAll("\\s+", " ").trim();

                            int maxLength = 40;
                            if (body.length() > maxLength) {
                                body = body.substring(0, maxLength) + "...";
                            }

                            LOGGER.atInfo().log("GET request recieved (status=%d): %s",
                                    response.statusCode(), body);
                        }
                    })
                    .exceptionally(ex -> {
                        LOGGER.atWarning().log("GET request failed", ex);
                        return null;
                    });

        } catch (Exception e) {
            LOGGER.atSevere().log("Unexpected error while sending GET request", e);
        }
    }

    @Override
    protected void shutdown() {
        // stop scheduler
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }

        // stop config watcher thread
        if (watchThread != null) {
            watchThread.interrupt();
            watchThread = null;
        }

        // close watchService
        if (watchService != null) {
            try {
                watchService.close();
            } catch (IOException e) {
                LOGGER.atWarning().log("Failed to close WatchService", e);
            }
            watchService = null;
        }

        LOGGER.atInfo().log("HytaleKuma shutdown complete");
    }
}
