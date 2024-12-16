package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.model.*;
import fr.cgi.learninghub.flashquizz.repository.QuizzRepository;
import fr.cgi.learninghub.flashquizz.resource.QuizzResource;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

@ApplicationScoped
public class QuizzService {

    private static final Logger log = Logger.getLogger(QuizzResource.class);

    @Inject
    QuizzRepository quizzRepository;

    @Transactional
    public Uni<Quizz> createQuizz(CreateQuizzBody createQuizzBody, String userId) {
        Quizz quizz = new Quizz(createQuizzBody, userId);

        return quizzRepository.createQuizz(quizz)
                .onFailure()
                    .invoke(e -> log.error(String.format("[Flashquizz@%s::createQuizz] Failed to create quizz : %s", this.getClass().getSimpleName(), e.getMessage())));
    }
}
