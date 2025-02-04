package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.constant.AppConfig;
import fr.cgi.learninghub.flashquizz.exception.file.FileDeleteException;
import fr.cgi.learninghub.flashquizz.exception.file.FileDownloadException;
import fr.cgi.learninghub.flashquizz.exception.file.FileNotFoundException;
import fr.cgi.learninghub.flashquizz.exception.file.FileUnreadableException;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.StreamingOutput;

import java.io.IOException;
import java.io.OutputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.FileInputStream;

@ApplicationScoped
public class FileStorage  {
    private final AppConfig appConfig;


    private static final Logger log = Logger.getLogger(FileStorage.class);


    @Inject
    public FileStorage(AppConfig config) {
        this.appConfig = config;
    }


    public Uni<StreamingOutput> getFromId(String id) {
        try {
            Path filePath = Path.of(appConfig.getStoragePath(), id);
            File file = filePath.toFile();

            if (!file.exists()) {
                log.error(String.format("[Flashquizz@%s::getFromId] Failed to find file %s", this.getClass().getSimpleName(), id));
                return Uni.createFrom().failure(new FileNotFoundException());
            }else if (!file.canRead()) {
                log.error(String.format("[Flashquizz@%s::getFromId] Failed to read file %s", this.getClass().getSimpleName(), id));
                return Uni.createFrom().failure(new FileUnreadableException());
            }

            StreamingOutput fileStream = new StreamingOutput() {
                @Override
                public void write(OutputStream output) throws IOException, WebApplicationException {
                    try (FileInputStream input = new FileInputStream(file)) {
                        byte[] buffer = new byte[1024];
                        int length;
                        while ((length = input.read(buffer)) != -1) {
                            output.write(buffer, 0, length);
                        }
                        output.flush();
                    }
                }
            };

            return Uni.createFrom().item(fileStream);
        } catch (Exception e) {
            log.error(String.format("[Flashquizz@%s::getFromId] Error downloading file %s : %s", this.getClass().getSimpleName(), id, e.getMessage()));
            return Uni.createFrom().failure(new FileDownloadException());
        }
    }

    public Uni<Void> deleteFromId(String id) {
        try {
            Path filePath = Path.of(appConfig.getStoragePath(), id);
            File file = filePath.toFile();

            if (!file.exists()) {
                log.error(String.format("[Flashquizz@%s::deleteFromId] Failed to find file %s", this.getClass().getSimpleName(), id));
                return Uni.createFrom().failure(new FileNotFoundException());
            }else if (!file.canRead()) {
                log.error(String.format("[Flashquizz@%s::deleteFromId] Failed to read file %s", this.getClass().getSimpleName(), id));
                return Uni.createFrom().failure(new FileUnreadableException());
            }

            Files.delete(filePath);

            return Uni.createFrom().voidItem();
        } catch (Exception e) {
            log.error(String.format("[Flashquizz@%s::deleteFromId] Error deleting file %s : %s", this.getClass().getSimpleName(), id, e.getMessage()));
            return Uni.createFrom().failure(new FileDeleteException());
        }
    }

}
