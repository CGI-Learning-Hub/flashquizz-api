package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.resource.QuizzResource;
import io.quarkus.hibernate.reactive.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

@ApplicationScoped
public class QuizzRepository implements PanacheRepository<Quizz> {

    private static final Logger log = Logger.getLogger(QuizzResource.class);

    public Uni<Quizz> createQuizz(Quizz quizz) {
        return persistAndFlush(quizz);
    }
}
