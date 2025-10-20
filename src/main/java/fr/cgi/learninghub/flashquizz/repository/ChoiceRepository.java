package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.entities.Choice;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class ChoiceRepository implements PanacheRepository<Choice> {

    public Uni<Choice> createChoice(Choice choice) {
        return Uni.createFrom().item(() -> {
            persist(choice);
            return choice;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Boolean> deleteAllChoicesByQuestionId(Long questionId) {
        return Uni.createFrom().item(() -> {
            long count = delete("question.id", questionId);
            return count >= 0;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Choice getWebsocketChoiceById(Long choiceId) {
        return findById(choiceId);
    }
}