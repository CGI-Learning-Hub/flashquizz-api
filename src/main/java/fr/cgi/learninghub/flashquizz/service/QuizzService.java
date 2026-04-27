package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.enums.DisplayRanking;
import fr.cgi.learninghub.flashquizz.enums.NbOfWinnersDisplayed;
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
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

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
        if (createQuizzRequest.getImage() == null) {
            return Uni.createFrom().failure(new QuizzCreateException());
        }
        Quizz quizz = new Quizz(createQuizzRequest, userId);
        return this.createQuizzEntity(quizz);
    }

    public Uni<Quizz> duplicateQuizz(Long quizzId, Optional<String> forcedAuthorId) {
        return this.getQuizzById(quizzId)
                .chain(quizz -> {
                    Uni<Void> ownershipCheck = forcedAuthorId.isPresent()
                            ? Uni.createFrom().voidItem() // bypass si pas de authorId
                            : securityHelper.checkOwnership(quizz).replaceWithVoid();

                    return ownershipCheck.chain(() -> {
                        Quizz copyQuizz = new Quizz(quizz)
                                .setAuthorId(forcedAuthorId.orElse(quizz.getAuthorId()))
                                .setDeletedAt(null)
                                .setTrash(false)
                                .setQuestions(new ArrayList<>())
                                .setGames(new ArrayList<>());

                        return this.createQuizzEntity(copyQuizz)
                                .chain(newQuizz -> {
                                    var source = (quizz.getQuestions() == null ? List.<Question>of() :
                                            quizz.getQuestions().stream()
                                                    .filter(q -> q.getDeletedAt() == null)
                                                    .toList());

                                    if (source.isEmpty()) return Uni.createFrom().item(newQuizz);
                                    return questionService.duplicateQuestions(source, newQuizz)
                                            .replaceWith(newQuizz);
                                });
                    });
                })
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
                                .chain(() -> {
                                    quizz.setDeletedAt(new Date());
                                    return quizzRepository.updateQuizz(quizz, quizz).replaceWithVoid();
                                })
                )
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "deleteQuizz",
                                String.format("Failed to delete quizz %d", quizzId),
                                new QuizzDeleteException()
                        ));
    }

    public Uni<Void> moveQuizzToTrash(Long id, Boolean trash) {
        return quizzRepository.getQuizzById(id)
                .onItem().ifNotNull().transformToUni(oldQuizz ->
                        securityHelper.checkOwnership(oldQuizz).chain(() -> {
                            oldQuizz.setTrash(Boolean.TRUE.equals(trash));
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
                        .chain(() -> {
                            if (quizz == null || quizz.getDeletedAt() != null) {
                                return Uni.createFrom().failure(new QuizzNotFoundException());
                            }
                            return Uni.createFrom().item(quizz);
                        }))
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
                            game != null ? game.getCode() : null    
                        )
                    );
                })
                .onFailure().recoverWithItem(failure -> {
                    return new QuizzApiResponse(
                        quizz, 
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

    public Uni<List<HomeQuizzApiResponse>> getAllQuizz(Boolean trash, String search, Integer page, Integer limit, String userId) {
        return quizzRepository.listAllQuizz(trash, search, page, limit, userId)
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "getAllQuizz",
                                "Failed to get all quizz %d",
                                new QuizzNotFoundException()
                        ));
    }

    private Uni<Quizz> updateQuizzEntity(Quizz oldQuizz, Quizz newQuizz){
        return quizzRepository.updateQuizz(oldQuizz, newQuizz)
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "updateQuizzEntity", "Failed to update quizz", err, new QuizzUpdateException()));
    }

    public Uni<QuizzApiResponse> duplicateQuizzFromEntity(Quizz quizz, String authorId) {
        Quizz copyQuizz = new Quizz(quizz)
                .setAuthorId(authorId)
                .setDeletedAt(null)
                .setTrash(false)
                .setQuestions(new ArrayList<>())
                .setGames(new ArrayList<>());

        return this.createQuizzEntity(copyQuizz)
                .chain(newQuizz -> {
                    var source = quizz.getQuestions() == null ? List.<Question>of() :
                            quizz.getQuestions().stream()
                                    .filter(q -> q.getDeletedAt() == null)
                                    .toList();
                    if (source.isEmpty()) return Uni.createFrom().item(newQuizz);
                    return questionService.duplicateQuestions(source, newQuizz).replaceWith(newQuizz);
                })
                .map(newQuizz -> new QuizzApiResponse(newQuizz, null))
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "duplicateQuizzFromEntity",
                                "Failed to duplicate quizz from entity",
                                new QuizzDuplicateException()
                        ));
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

    @Transactional
    public Quizz createTemplateQuizz(String title, List<Question> questions) {
        Quizz quizz = new Quizz();
        quizz.setTitle(title)
                .setAuthorId(null)
                .setImage("")
                .setPublic(false)
                .setTrash(false)
                .setDisplayRanking(DisplayRanking.NEVER)
                .setNbOfWinnersDisplayed(NbOfWinnersDisplayed.THREE)
                .setQuestions(new ArrayList<>())
                .setGames(new ArrayList<>());

        quizzRepository.persist(quizz);

        questions.forEach(q -> {
            q.setQuizz(quizz)
                    .setOrderNum((long) (quizz.getQuestions().size() + 1));
            if (q.getChoices() != null) {
                q.getChoices().forEach(c -> c.setQuestion(q));
            }
            quizz.getQuestions().add(q);
        });

        return quizz;
    }
}
