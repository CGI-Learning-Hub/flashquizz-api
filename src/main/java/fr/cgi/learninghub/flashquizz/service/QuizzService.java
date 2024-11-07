package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.*;
import fr.cgi.learninghub.flashquizz.model.*;
import fr.cgi.learninghub.flashquizz.repository.QuizzRepository;
import fr.cgi.learninghub.flashquizz.resource.QuizzResource;
import fr.cgi.learninghub.flashquizz.util.QuizzFactory;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@ApplicationScoped
public class QuizzService {


    private static final Logger log = Logger.getLogger(QuizzResource.class);

    @Inject
    QuizzRepository quizzRepository;

    @WithTransaction
    public Uni<Void> createQuizz(CreateQuizzBody createQuizzBody) {
        return quizzRepository.
                createQuizz(QuizzFactory.fromCreateQuizzBody(createQuizzBody)).
                replaceWithVoid();
    }
}
