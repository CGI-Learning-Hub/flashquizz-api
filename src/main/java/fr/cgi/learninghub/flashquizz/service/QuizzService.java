package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.exception.file.FileDeleteException;
import fr.cgi.learninghub.flashquizz.exception.quizz.*;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.SecurityHelper;
import fr.cgi.learninghub.flashquizz.helper.UniFailureHelper;
import fr.cgi.learninghub.flashquizz.model.quizz.CreateQuizzRequest;
import fr.cgi.learninghub.flashquizz.model.quizz.HomeQuizzApiResponse;
import fr.cgi.learninghub.flashquizz.model.quizz.QuizzApiResponse;
import fr.cgi.learninghub.flashquizz.repository.QuizzRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;

@Transactional
@ApplicationScoped
public class QuizzService {
    @Inject
    QuizzRepository quizzRepository;
    @Inject
    FilesService filesService;
    @Inject
    SecurityHelper securityHelper;
    @Inject
    QuestionService questionService;
    @Inject
    GameService gameService;


    public Uni<Quizz> createQuizz(CreateQuizzRequest createQuizzRequest, String userId) {
        Quizz quizz = new Quizz(createQuizzRequest, userId);
        return this.createQuizzEntity(quizz);
    }

    public Uni<Quizz> duplicateQuizz(Long quizzId){
        return this.getQuizzById(quizzId)
                .chain(quizz -> securityHelper.checkOwnership(quizz).chain(() -> {
                    Quizz copyQuizz = new Quizz(quizz);
                    copyQuizz.setQuestions(new ArrayList<>());
                    return this.createQuizzEntity(copyQuizz)
                        .chain(newQuizz -> {
                            if (quizz.getQuestions() == null || quizz.getQuestions().isEmpty()) {
                                return Uni.createFrom().item(newQuizz);
                            }
                            return questionService.duplicateQuestions(quizz.getQuestions(), newQuizz)
                                    .chain(() -> this.getQuizzById(newQuizz.id));
                        });
                }))
                .onFailure()
                .recoverWithUni(
                    UniFailureHelper.recoverFailureWithLog(
                            this.getClass().getSimpleName(),
                            "duplicateQuizz",
                            String.format("Failed to duplicate quizz %d", quizzId),
                            new QuizzDuplicateException()
                    ));
    }

    public Uni<Quizz> updateQuizz(Long quizzId, CreateQuizzRequest updateQuizzBody) {
        return this.getQuizzById(quizzId)
                .chain(oldQuizz ->
                        securityHelper.checkOwnership(oldQuizz).chain(() -> {
                            if (updateQuizzBody.getImage() != null) {
                                return deleteFileIfNoDuplicate(oldQuizz)
                                        .chain(() -> updateQuizzEntity(oldQuizz, new Quizz(updateQuizzBody, oldQuizz.getAuthorId())));
                            } else {
                                return updateQuizzEntity(oldQuizz, new Quizz(updateQuizzBody, oldQuizz.getAuthorId()));
                            }
                        }))
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "updateQuizz",
                                String.format("Failed to update quizz %d", quizzId),
                                new QuizzUpdateException()
                        ));
    }

    public Uni<Void> deleteQuizz(Long quizzId) {
        return this.getQuizzById(quizzId)
                .chain(quizz ->
                        securityHelper.checkOwnership(quizz)
                                .chain(() -> this.deleteFileIfNoDuplicate(quizz))
                )
                .chain(() -> deleteQuizzEntity(quizzId))
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "deleteQuizz",
                                String.format("Failed to delete quizz %d", quizzId),
                                new QuizzDeleteException()
                        ));
    }

    public Uni<Void> moveQuizzToTrash(Long id, Boolean deleted) {
        return quizzRepository.getQuizzById(id)
                .onItem().ifNotNull().transformToUni(oldQuizz ->
                        securityHelper.checkOwnership(oldQuizz).chain(() -> {
                            oldQuizz.setDeleted(deleted);
                            return quizzRepository.updateQuizz(oldQuizz, oldQuizz);
                        }))
                .replaceWithVoid()
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "moveQuizzToTrash",
                                String.format("Failed to move quizz %d in trash", id),
                                new QuizzUpdateException()
                        ));
    }

    public Uni<Quizz> getQuizzById(Long quizzId){
        return quizzRepository.getQuizzById(quizzId)
                .chain(quizz ->
                        securityHelper.checkOwnership(quizz)
                                .chain(() -> Uni.createFrom().item(quizz)))
                .onItem().ifNull().fail()
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "getQuizzById",
                                String.format("Failed to get quizz %d", quizzId),
                                new QuizzNotFoundException()
                        ));
    }

    public Uni<QuizzApiResponse> getQuizzWithGameById(Long quizzId) {
        return getQuizzById(quizzId)
            .onItem().ifNull().fail()
            .chain(quizz -> gameService.getGameActiveByQuizzId(quizzId)
                .chain(game -> {
                    return Uni.createFrom().item(
                        new QuizzApiResponse(
                            quizz, 
                            quizz.getQuestions() != null ? quizz.getQuestions().size() : 0, 
                            game != null ? game.getCode() : null    
                        )
                    );
                })
                .onFailure().recoverWithItem(failure -> {
                    return new QuizzApiResponse(
                        quizz, 
                        quizz.getQuestions() != null ? quizz.getQuestions().size() : 0, 
                        null
                    );
                })
            )
            .onFailure()
            .recoverWithUni(
                UniFailureHelper.recoverFailureWithLog(
                    this.getClass().getSimpleName(),
                    "getQuizzWithGameById",
                    String.format("Failed to get quizz with game %d", quizzId),
                    new QuizzNotFoundException()
                ));
    }

    public Uni<List<HomeQuizzApiResponse>> getAllQuizz(Boolean deleted, String search, Integer page, Integer limit, String userId) {
        return quizzRepository.listAllQuizz(deleted, search, page, limit, userId)
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "getAllQuizz",
                                "Failed to get all quizz %d",
                                new QuizzNotFoundException()
                        ));
    }

    private Uni<Void> deleteQuizzEntity(Long quizzId) {
        return quizzRepository.deleteQuizz(quizzId)
                .chain(Unchecked.function(wasSuccessfull -> {
                    if(!wasSuccessfull){
                        throw new QuizzDeleteException();
                    }
                    return Uni.createFrom().voidItem();
                }))
                .replaceWithVoid()
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(
                        this.getClass().getSimpleName(),
                        "deleteQuizzEntity",
                        String.format("Failed to delete quizz %d", quizzId),
                        err,
                        new QuizzDeleteException()));
    }

    private Uni<Quizz> updateQuizzEntity(Quizz oldQuizz, Quizz newQuizz){
        return quizzRepository.updateQuizz(oldQuizz, newQuizz)
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "updateQuizzEntity", "Failed to update quizz", err, new QuizzUpdateException()));
    }

    private Uni<Void> deleteFileIfNoDuplicate(Quizz quizz){
        return quizzRepository.getQuizzCountByFiles(quizz)
                .chain(count -> filesService.deleteFile(count, quizz.getImage()))
                .replaceWithVoid()
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "deleteFileIfNoDuplicate", "Failed to delete ImageFile", err, new FileDeleteException()));
    }


    private Uni<Quizz> createQuizzEntity(Quizz quizz){
        return quizzRepository.createQuizz(quizz)
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "createQuizzEntity", "Failed to create quizz", err, new QuizzCreateException()));
    }
}
