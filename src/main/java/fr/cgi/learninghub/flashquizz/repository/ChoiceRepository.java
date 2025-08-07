package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.model.choice.UpdateChoiceRequest;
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
            persistAndFlush(choice);
            return choice;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Choice> getChoiceById(Long choiceId) {
        return Uni.createFrom().item(() -> findById(choiceId)).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Choice> updateChoice(Choice oldChoice, UpdateChoiceRequest updateRequest) {
        return Uni.createFrom().item(() -> {
            oldChoice.update(updateRequest);
            return oldChoice;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Boolean> deleteChoice(Long choiceId) {
        return Uni.createFrom().item(() -> deleteById(choiceId))
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Choice getWebsocketChoiceById(Long choiceId) {
        return findById(choiceId);
    }
}
