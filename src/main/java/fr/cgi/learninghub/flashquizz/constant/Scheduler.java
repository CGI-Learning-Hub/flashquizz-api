package fr.cgi.learninghub.flashquizz.constant;

public class Scheduler {
    private Scheduler() {
    }

    public static final String CLEANUP_EXPIRED_GAMES_CRON = "${game.cleanup.cron:0 0 * * * ?}";

    public static final String CLEANUP_EXPIRED_GAMES_SQL = """
            UPDATE game
            SET finished_date = NOW(),
                status = 'STOPPED'
            WHERE created_date IS NOT NULL
              AND created_date < NOW() - INTERVAL '1 hour'
              AND finished_date IS NULL
            """;
}