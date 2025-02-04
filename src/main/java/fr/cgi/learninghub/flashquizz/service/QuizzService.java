package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.exception.file.FileDeleteException;
import fr.cgi.learninghub.flashquizz.exception.quizz.*;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.model.quizz.CreateQuizzBody;
import fr.cgi.learninghub.flashquizz.model.quizz.ResponseHomeQuizz;
import fr.cgi.learninghub.flashquizz.repository.QuizzRepository;
import fr.cgi.learninghub.flashquizz.resource.QuizzResource;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.util.List;

@Transactional
@ApplicationScoped
public class QuizzService {

    private static final Logger log = Logger.getLogger(QuizzResource.class);

    @Inject
    QuizzRepository quizzRepository;
    @Inject
    private FilesService filesService;

    public Uni<Quizz> createQuizz(CreateQuizzBody createQuizzBody, String userId) {
        Quizz quizz = new Quizz(createQuizzBody, userId);

        return this.createQuizzEntity(quizz);
    }

    public Uni<Quizz> duplicateQuizz(Long quizzId){
        return this.getQuizzById(quizzId)
                .chain(quizz -> {
                    Quizz copy = new Quizz(quizz);
                    return this.createQuizzEntity(copy);
                })
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "duplicateQuizz", "Failed to duplicate quizz", err, new QuizzDuplicateException()));
    }

    public Uni<Quizz> updateQuizz(Long quizzId, CreateQuizzBody updateQuizzBody) {
        return this.getQuizzById(quizzId)
                .chain(oldQuizz -> {
                    if (updateQuizzBody.getImage() != null) {
                        return deleteFileIfNoDuplicate(oldQuizz)
                                .chain(() -> updateQuizzEntity(oldQuizz, new Quizz(updateQuizzBody, oldQuizz.getAuthorId())));
                    } else {
                        return updateQuizzEntity(oldQuizz, new Quizz(updateQuizzBody, oldQuizz.getAuthorId()));
                    }
                })
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "updateQuizz", "Failed to update quizz", err, new QuizzUpdateException()));
    }

    public Uni<Void> deleteQuizz(Long quizzId) {
        return this.getQuizzById(quizzId)
                .chain(this::deleteFileIfNoDuplicate)
                .chain(() -> deleteQuizzEntity(quizzId))
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(
                        this.getClass().getSimpleName(),
                        "deleteQuizz",
                        String.format("Failed to delete quizz %d", quizzId),
                        err,
                        new QuizzDeleteException()));
    }

    public Uni<Void> moveQuizzToTrash(Long id, Boolean deleted) {
        return quizzRepository.getQuizzById(id)
                .onItem().ifNotNull().transformToUni(oldQuizz -> {
                    oldQuizz.setDeleted(deleted);
                    return quizzRepository.updateQuizz(oldQuizz, oldQuizz);
                })
                .replaceWithVoid()
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(
                        this.getClass().getSimpleName(),
                        "moveQuizzToTrash",
                        String.format("Failed to move quizz %d in trash", id),
                        err,
                        new QuizzUpdateException()));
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


    public Uni<Quizz> getQuizzById(Long quizzId){
        return quizzRepository.getQuizzById(quizzId)
                .onItem().ifNull().fail()
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "getQuizzById", "Failed to get quizz", err, new QuizzNotFoundException()));
    }

    private Uni<Quizz> createQuizzEntity(Quizz quizz){
        return quizzRepository.createQuizz(quizz)
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "createQuizzEntity", "Failed to create quizz", err, new QuizzCreateException()));
    }

    public Uni<List<ResponseHomeQuizz>> getAllQuizz(Boolean deleted, String search, Integer page, Integer limit, String userId) {
        return quizzRepository.listAllQuizz(deleted, search, page, limit, userId)
            .onFailure()
            .recoverWithUni(err -> {
                log.error(String.format("[Flashquizz@%s::getAllQuizz] Failed to get all quizz : %s", this.getClass().getSimpleName(), err.getMessage()));
                return Uni.createFrom().failure(new QuizzNotFoundException());
            });
    }
}
