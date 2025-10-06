package fr.cgi.learninghub.flashquizz.scheduler;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import javax.sql.DataSource;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.stream.Collectors;

import fr.cgi.learninghub.flashquizz.constant.Scheduler;

@ApplicationScoped
public class GameCleanupScheduler {

    private static final Logger log = Logger.getLogger(GameCleanupScheduler.class);
    private static final String LOG_HEADER = "[Scheduler@GameCleanupScheduler::cleanupExpiredGames]";

    @ConfigProperty(name = "game.cleanup.enabled", defaultValue = "true")
    boolean cleanupEnabled;

    @ConfigProperty(name = "quarkus.flyway.schemas")
    List<String> schemas;

    @Inject
    DataSource dataSource;

    @Scheduled(cron = Scheduler.CLEANUP_EXPIRED_GAMES_CRON)
    public void cleanupExpiredGames() {
        if (!cleanupEnabled) {
            log.debug(LOG_HEADER + " Game cleanup is disabled via configuration");
            return;
        }

        log.info(LOG_HEADER + " Starting game cleanup process");

        try (InputStream inputStream = getClass().getResourceAsStream(Scheduler.CLEANUP_EXPIRED_GAMES_PATH)) {

            if (inputStream == null) {
                log.error(LOG_HEADER + " SQL file not found: " + Scheduler.CLEANUP_EXPIRED_GAMES_PATH);
                return;
            }

            String sql = new BufferedReader(new InputStreamReader(inputStream))
                    .lines()
                    .collect(Collectors.joining("\n"));

            schemas.forEach(schema -> {
                log.info(LOG_HEADER + " Proceeding cleanup for schema: " + schema);

                try (Connection conn = dataSource.getConnection();
                        Statement stmt = conn.createStatement()) {

                    stmt.execute("SET search_path TO " + schema);
                    int updatedCount = stmt.executeUpdate(sql);

                    log.info(LOG_HEADER + " Cleanup completed for schema: " + schema + ". Stopped " + updatedCount
                            + " games");

                } catch (Exception e) {
                    log.error(LOG_HEADER + " Error during cleanup for schema: " + schema + " : " + e.getMessage());
                }
            });

            log.info(LOG_HEADER + " Game cleanup process completed");

        } catch (Exception e) {
            log.error(LOG_HEADER + " Error during game cleanup: " + e.getMessage());
        }
    }
}