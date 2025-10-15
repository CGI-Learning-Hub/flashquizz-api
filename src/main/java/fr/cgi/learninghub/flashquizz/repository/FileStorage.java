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

import fr.cgi.learninghub.flashquizz.model.RangeFileData;

@ApplicationScoped
public class FileStorage {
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
                log.error(String.format("[Flashquizz@%s::getFromId] Failed to find file %s",
                        this.getClass().getSimpleName(), id));
                return Uni.createFrom().failure(new FileNotFoundException());
            } else if (!file.canRead()) {
                log.error(String.format("[Flashquizz@%s::getFromId] Failed to read file %s",
                        this.getClass().getSimpleName(), id));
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
            log.error(String.format("[Flashquizz@%s::getFromId] Error downloading file %s : %s",
                    this.getClass().getSimpleName(), id, e.getMessage()));
            return Uni.createFrom().failure(new FileDownloadException());
        }
    }

    public Uni<Void> deleteFromId(String id) {
        try {
            Path filePath = Path.of(appConfig.getStoragePath(), id);
            File file = filePath.toFile();

            if (!file.exists()) {
                log.error(String.format("[Flashquizz@%s::deleteFromId] Failed to find file %s",
                        this.getClass().getSimpleName(), id));
                return Uni.createFrom().failure(new FileNotFoundException());
            } else if (!file.canRead()) {
                log.error(String.format("[Flashquizz@%s::deleteFromId] Failed to read file %s",
                        this.getClass().getSimpleName(), id));
                return Uni.createFrom().failure(new FileUnreadableException());
            }

            Files.delete(filePath);

            return Uni.createFrom().voidItem();
        } catch (Exception e) {
            log.error(String.format("[Flashquizz@%s::deleteFromId] Error deleting file %s : %s",
                    this.getClass().getSimpleName(), id, e.getMessage()));
            return Uni.createFrom().failure(new FileDeleteException());
        }
    }

    public Uni<RangeFileData> getPartialFromId(String id, long start, long end) {
        try {
            Path filePath = Path.of(appConfig.getStoragePath(), id);
            File file = filePath.toFile();

            if (!file.exists()) {
                return Uni.createFrom().failure(new FileNotFoundException());
            } else if (!file.canRead()) {
                return Uni.createFrom().failure(new FileUnreadableException());
            }

            long fileLength = file.length();
            long actualEnd = (end == -1) ? fileLength - 1 : end;
            long contentLength = actualEnd - start + 1;

            StreamingOutput fileStream = output -> {
                try (FileInputStream input = new FileInputStream(file)) {
                    input.skip(start);
                    byte[] buffer = new byte[8192];
                    long remaining = contentLength;
                    int bytesRead;

                    while (remaining > 0
                            && (bytesRead = input.read(buffer, 0, (int) Math.min(buffer.length, remaining))) != -1) {
                        output.write(buffer, 0, bytesRead);
                        remaining -= bytesRead;
                    }
                    output.flush();
                }
            };

            return Uni.createFrom().item(new RangeFileData(fileStream, fileLength, start, actualEnd, contentLength));
        } catch (Exception e) {
            return Uni.createFrom().failure(new FileDownloadException());
        }
    }


}
