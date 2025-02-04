package fr.cgi.learninghub.flashquizz.service;


import fr.cgi.learninghub.flashquizz.exception.file.FileDeleteException;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.repository.FileStorage;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@ApplicationScoped
public class FilesService {

    private static final Logger log = Logger.getLogger(FilesService.class);

    private final FileStorage fileStorage;

    @Inject
    public FilesService(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    public Uni<Void> deleteFile(Long count, String fileName) {
        if (count != 1) {
            return Uni.createFrom().voidItem(); // file is already used
        }
        return fileStorage.deleteFromId(fileName)
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(),
                        "deleteFile",
                        String.format("Error deleting file %s", fileName),
                        err,
                        new FileDeleteException()
                ));
    }
}
