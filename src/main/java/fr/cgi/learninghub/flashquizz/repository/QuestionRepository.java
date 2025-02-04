package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.entities.Question;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class QuestionRepository implements PanacheRepository<Question> {

    public Uni<Question> createQuestion(Question question) {
        return Uni.createFrom().item(() -> {
            persistAndFlush(question);
            return question;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Question> getQuestionById(Long questionId) {
        return Uni.createFrom().item(() ->  (Question) Question.findById(questionId))
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

}
