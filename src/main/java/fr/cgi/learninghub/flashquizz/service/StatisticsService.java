package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.model.stats.GameStatsApiResponse;
import fr.cgi.learninghub.flashquizz.model.stats.GameUserStatsApiResponse;
import fr.cgi.learninghub.flashquizz.model.stats.QuestionStatsApiResponse;
import fr.cgi.learninghub.flashquizz.model.stats.QuizzStatsApiResponse;
import fr.cgi.learninghub.flashquizz.repository.GameRepository;
import fr.cgi.learninghub.flashquizz.repository.GameUserRepository;
import fr.cgi.learninghub.flashquizz.repository.QuestionRepository;
import fr.cgi.learninghub.flashquizz.repository.QuizzRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

import java.util.Date;

@ApplicationScoped
public class StatisticsService {

    @Inject
    GameRepository gameRepository;

    @Inject
    GameUserRepository gameUserRepository;

    @Inject
    QuizzRepository quizzRepository;

    @Inject
    QuestionRepository questionRepository;

    public Uni<Response> getGameCreatedWithOneGameUser(Date start, Date end) {
        return gameRepository.countAllGames(start, end)
                .chain(total -> gameRepository.countGamesWithAtLeastOneUser(start, end)
                        .map(atLeastOne -> new GameStatsApiResponse(total, atLeastOne)))
                .map(payload -> Response.ok(payload).build());
    }

    public Uni<Response> getGameUsersHaveResponded(Date start, Date end) {
        return gameUserRepository.countAllUsers(start, end)
                .chain(total -> gameUserRepository.countUsersResponded(start, end)
                        .map(responded -> new GameUserStatsApiResponse(total, responded, Math.max(0L, total - responded))))
                .map(payload -> Response.ok(payload).build());
    }

    public Uni<Response> getQuizzStats(Date start, Date end) {
        return quizzRepository.countAllNotDeleted(start, end)
                .chain(total -> quizzRepository.countPrivateNotDeleted(start, end)
                        .chain(priv -> quizzRepository.countPublicNotDeleted(start, end)
                                .chain(pub -> quizzRepository.countDeleted(start, end)
                                        .map(deleted -> new QuizzStatsApiResponse(total, priv, pub, deleted))
                                )
                        )
                )
                .map(payload -> Response.ok(payload).build());
    }

    public Uni<Response> getQuestionStats(Date start, Date end) {
        return questionRepository.countActiveQuestions(start, end)
                .chain(active -> questionRepository.countDeletedQuestions(start, end)
                        .chain(deleted -> questionRepository.countDistinctQuizzWithActiveQuestions(start, end)
                                .map(quizzWithQuestions -> {
                                    long total = active + deleted;
                                    double avg = (quizzWithQuestions > 0)
                                            ? ((double) active) / quizzWithQuestions
                                            : 0.0;
                                    return new QuestionStatsApiResponse(total, active, deleted, avg);
                                })
                        )
                )
                .map(payload -> Response.ok(payload).build());
    }
}
