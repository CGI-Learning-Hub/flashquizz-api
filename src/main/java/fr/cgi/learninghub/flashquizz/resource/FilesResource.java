package fr.cgi.learninghub.flashquizz.resource;

import fr.cgi.learninghub.flashquizz.constants.Field;
import fr.cgi.learninghub.flashquizz.exception.FileDownloadException;
import fr.cgi.learninghub.flashquizz.exception.FileNotFoundException;
import fr.cgi.learninghub.flashquizz.repository.FileStorage;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Produces(MediaType.APPLICATION_OCTET_STREAM)
@Consumes(MediaType.APPLICATION_JSON)
@Path("/files")
public class FilesResource {

    private final FileStorage fileStorage;

    @Inject
    public FilesResource(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    @GET
    @Path("/{id}")
    public Response downloadFile(@PathParam(Field.ID) String id) {
        return fileStorage.getFromId(id)
                .onItem().transform(stream -> Response.ok(stream)
                        .header(Field.CONTENT_DISPOSITION, "attachment; filename=\"" + id + "\"")
                        .build())
                .onFailure().recoverWithItem(throwable -> {
                    if (throwable instanceof FileNotFoundException) {
                        return new FileNotFoundException().getResponse();
                    } else {
                        return new FileDownloadException().getResponse();
                    }
                })
                .await().indefinitely();
    }
}
