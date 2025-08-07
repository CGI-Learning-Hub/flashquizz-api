package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.exception.choice.ChoiceDeleteException;
import fr.cgi.learninghub.flashquizz.exception.choice.ChoiceNotFoundException;
import fr.cgi.learninghub.flashquizz.exception.choice.ChoiceUpdateException;
import fr.cgi.learninghub.flashquizz.exception.choice.ChoiceCreateException;
import fr.cgi.learninghub.flashquizz.exception.question.QuestionNotFoundException;
import fr.cgi.learninghub.flashquizz.exception.quizz.QuizzNotFoundException;
import fr.cgi.learninghub.flashquizz.helper.SecurityHelper;
import fr.cgi.learninghub.flashquizz.helper.UniFailureHelper;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceRequest;
import fr.cgi.learninghub.flashquizz.model.choice.UpdateChoiceRequest;
import fr.cgi.learninghub.flashquizz.repository.ChoiceRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@Transactional
@ApplicationScoped
public class ChoiceService {

    @Inject
    ChoiceRepository choiceRepository;

    @Inject
    QuestionService questionService;

    @Inject
    SecurityHelper securityHelper;

    public Uni<Choice> createChoice(CreateChoiceRequest createChoiceRequest, Long quizzId, Long questionId) {
        return questionService.getQuestionById(quizzId, questionId)
            .map(question -> new Choice(createChoiceRequest,  question))
            .flatMap(this::createChoiceEntity);
    }

    private Uni<Choice> createChoiceEntity(Choice choice){
        return choiceRepository.createChoice(choice)
            .onFailure()
            .recoverWithUni(
                    UniFailureHelper.recoverFailureWithLog(
                            this.getClass().getSimpleName(),
                            "createChoiceEntity",
                            "Failed to create question choice",
                            new ChoiceCreateException()
                    )
            );
    }

    public Uni<Choice> getChoiceById(Long choiceId) {
        return choiceRepository.getChoiceById(choiceId)
            .chain(choice -> securityHelper.checkOwnership(choice)
                    .chain(() -> Uni.createFrom().item(choice)))
            .onItem().ifNull().failWith(new ChoiceNotFoundException())
            .onFailure()
            .recoverWithUni(
                UniFailureHelper.recoverFailureWithLog(
                        this.getClass().getSimpleName(),
                        "getChoiceById",
                        "Failed to get choice",
                        new ChoiceNotFoundException()
                )
            );
    }


    public Uni<Choice> updateChoice(Long quizzId, Long questionId, Long choiceId, UpdateChoiceRequest updateChoiceRequest) {
        return this.getChoiceById(choiceId)
            .chain(choice -> verifyChoiceHierarchy(choice, quizzId, questionId))
            .chain(choice -> choiceRepository.updateChoice(choice, updateChoiceRequest))
            .onFailure()
            .recoverWithUni(
                    UniFailureHelper.recoverFailureWithLog(
                            this.getClass().getSimpleName(),
                            "updateChoice",
                            "Failed to update choice",
                            new ChoiceUpdateException()
                    )
            );
    }

    public Uni<Void> deleteChoice(Long quizzId, Long questionId, Long choiceId) {
        return this.getChoiceById(choiceId)
            .chain(choice -> verifyChoiceHierarchy(choice, quizzId, questionId))
            .chain(choice -> securityHelper.checkOwnership(choice))
            .chain(() -> choiceRepository.deleteChoice(choiceId))
            .chain(Unchecked.function(wasSuccessful -> {
                if (!wasSuccessful){
                    throw new ChoiceDeleteException();
                }
                return Uni.createFrom().voidItem();
            }))
            .replaceWithVoid()
            .onFailure()
            .recoverWithUni(
                UniFailureHelper.recoverFailureWithLog(
                        this.getClass().getSimpleName(),
                        "deleteChoice",
                        String.format("Failed to delete choice %d", choiceId),
                        new ChoiceDeleteException()
                ));
    }

    private Uni<Choice> verifyChoiceHierarchy(Choice choice, Long quizzId, Long questionId) {
        if (!choice.getQuestion().getQuizz().getId().equals(quizzId)) {
            return Uni.createFrom().failure(new QuizzNotFoundException());
        }
        if (!choice.getQuestion().getId().equals(questionId)) {
            return Uni.createFrom().failure(new QuestionNotFoundException());
        }
        return Uni.createFrom().item(choice);
    }

    // This method is used for WebSocket to get a choice by its ID without ownership check without Uni and reactive part
    public Choice getWebsocketChoiceById(Long choiceId) {
        return choiceRepository.getWebsocketChoiceById(choiceId);
    }
}
