package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.exception.choice.ChoiceUpdateException;
import fr.cgi.learninghub.flashquizz.helper.UniFailureHelper;
import fr.cgi.learninghub.flashquizz.model.choice.UpdateChoiceRequest;
import fr.cgi.learninghub.flashquizz.repository.ChoiceRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;

@Transactional
@ApplicationScoped
public class ChoiceService {

    @Inject
    ChoiceRepository choiceRepository;

    @Inject
    QuestionService questionService;

    public Uni<Void> updateAllChoices(Long quizzId, Long questionId, List<UpdateChoiceRequest> choicesRequests) {
        return questionService.getQuestionByIdWithLock(quizzId, questionId)
                .chain(question -> choiceRepository.deleteAllChoicesByQuestionId(questionId)
                        .chain(deleted -> createAllChoicesSequentially(question, choicesRequests)))
                .replaceWithVoid()
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "updateAllChoices",
                                "Failed to update all choices",
                                new ChoiceUpdateException()));
    }

    private Uni<List<Choice>> createAllChoicesSequentially(Question question,
            List<UpdateChoiceRequest> choicesRequests) {
        List<Choice> createdChoices = new ArrayList<>();

        Uni<List<Choice>> chain = Uni.createFrom().item(createdChoices);

        for (UpdateChoiceRequest request : choicesRequests) {
            chain = chain.chain(choices -> {
                Choice choice = new Choice();
                choice.setTitle(request.getTitle());
                choice.setIsCorrect(request.isCorrect() != null ? request.isCorrect() : false);
                choice.setQuestion(question);

                return choiceRepository.createChoice(choice)
                        .invoke(createdChoice -> choices.add(createdChoice))
                        .replaceWith(choices);
            });
        }

        return chain;
    }

    public Choice getWebsocketChoiceById(Long choiceId) {
        return choiceRepository.getWebsocketChoiceById(choiceId);
    }
}