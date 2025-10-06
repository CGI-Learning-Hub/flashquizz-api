package fr.cgi.learninghub.flashquizz.constant;

public class Scheduler {
    private Scheduler() {
    }

    public static final String BASE_PATH_SQL = "/db/scheduler/";
    public static final String CLEANUP_EXPIRED_GAMES_PATH = BASE_PATH_SQL + "cleanup-expired-games.sql";

    public static final String CLEANUP_EXPIRED_GAMES_CRON = "${game.cleanup.cron:0 0 * * * ?}";
}
