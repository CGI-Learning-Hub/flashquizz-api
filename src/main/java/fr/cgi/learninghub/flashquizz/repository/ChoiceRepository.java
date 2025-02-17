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
            persistAndFlush(choice);
            return choice;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }
}
