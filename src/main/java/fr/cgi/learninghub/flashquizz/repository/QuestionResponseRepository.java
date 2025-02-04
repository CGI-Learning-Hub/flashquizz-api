package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.entities.QuestionResponse;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class QuestionResponseRepository implements PanacheRepository<QuestionResponse> {

    public Uni<QuestionResponse> createResponse(QuestionResponse questionResponse) {
        return Uni.createFrom().item(() -> {
            persistAndFlush(questionResponse);
            return questionResponse;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }
}
