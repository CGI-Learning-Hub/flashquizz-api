package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.resource.QuizzResource;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

@ApplicationScoped
public class QuizzRepository implements PanacheRepository<Quizz> {

    private static final Logger log = Logger.getLogger(QuizzResource.class);

    @Transactional
    public Uni<Quizz> createQuizz(Quizz quizz) {
        return Uni.createFrom().item(() -> {
            persistAndFlush(quizz);
            return quizz;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    @Transactional
    public Uni<Quizz> getQuizzById(Long quizzId) {
        return Uni.createFrom().item(() -> (Quizz) Quizz.findById(quizzId))
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }
}
