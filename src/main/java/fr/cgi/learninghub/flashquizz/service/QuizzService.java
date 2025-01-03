package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.exception.QuizzCreateException;
import fr.cgi.learninghub.flashquizz.exception.QuizzDuplicateException;
import fr.cgi.learninghub.flashquizz.exception.QuizzNotFoundException;
import fr.cgi.learninghub.flashquizz.model.*;
import fr.cgi.learninghub.flashquizz.repository.QuizzRepository;
import fr.cgi.learninghub.flashquizz.resource.QuizzResource;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.util.List;

@Transactional
@ApplicationScoped
public class QuizzService {

    private static final Logger log = Logger.getLogger(QuizzResource.class);

    @Inject
    QuizzRepository quizzRepository;

    public Uni<Quizz> createQuizz(CreateQuizzBody createQuizzBody, String userId) {
        Quizz quizz = new Quizz(createQuizzBody, userId);

        return createQuizz(quizz);
    }

    public Uni<Quizz> duplicateQuizz(Long quizzId){
        return this.getQuizzById(quizzId)
                .chain(quizz -> {
                    Quizz copy = new Quizz(quizz);
                    return this.createQuizz(copy);
                })
                .onFailure()
                .recoverWithUni(err -> {
                    log.error(String.format("[Flashquizz@%s::duplicateQuizz] Failed to duplicate quizz : %s", this.getClass().getSimpleName(), err.getMessage()));
                    return Uni.createFrom().failure(new QuizzDuplicateException());
                });
    }

    @Transactional
    public Uni<Quizz> getQuizzById(Long quizzId){
        return quizzRepository.getQuizzById(quizzId)
                .onFailure()
                .recoverWithUni(err -> {
                    log.error(String.format("[Flashquizz@%s::getQuizzById] Failed to get quizz : %s", this.getClass().getSimpleName(), err.getMessage()));
                    return Uni.createFrom().failure(new QuizzNotFoundException());
                });
    }

    private Uni<Quizz> createQuizz(Quizz quizz){
        return quizzRepository.createQuizz(quizz)
                .onFailure()
                .recoverWithUni(err -> {
                    log.error(String.format("[Flashquizz@%s::createQuizz] Failed to create quizz : %s", this.getClass().getSimpleName(), err.getMessage()));
                    return Uni.createFrom().failure(new QuizzCreateException());
                });
    }

    @Transactional
    public Uni<List<ResponseHomeQuizz>> getAllQuizz(Boolean deleted, String search, Integer page, Integer limit, String userId) {
        return quizzRepository.listAllQuizz(deleted, search, page, limit, userId)
            .onFailure()
            .recoverWithUni(err -> {
                log.error(String.format("[Flashquizz@%s::getAllQuizz] Failed to get all quizz : %s", this.getClass().getSimpleName(), err.getMessage()));
                return Uni.createFrom().failure(new QuizzNotFoundException());
            });
    }
}
