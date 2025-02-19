package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.model.question.UpdateQuestionRequest;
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

    public Uni<Question> updateQuestion(Question oldQuestion, UpdateQuestionRequest updateRequest) {
        return Uni.createFrom().item(() -> {
            oldQuestion.update(updateRequest);
            return oldQuestion;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Boolean> deleteQuestion(Long questionId) {
        return Uni.createFrom().item(() -> delete(Field.ID, questionId) > 0)
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> getQuestionCountByFiles(Question question) {
        return Uni.createFrom().item(() -> Question.find(Field.MEDIA_FILE, question.getMediaFile()).count())
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }
}
