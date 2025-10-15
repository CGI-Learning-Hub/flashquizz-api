package fr.cgi.learninghub.flashquizz.resource;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.exception.file.FileDownloadException;
import fr.cgi.learninghub.flashquizz.exception.file.FileNotFoundException;
import fr.cgi.learninghub.flashquizz.repository.FileStorage;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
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
    public Response downloadFile(@PathParam(Field.ID) String id, @Context HttpHeaders headers) {
        String rangeHeader = headers.getHeaderString("Range");

        if (rangeHeader == null) {
            return fileStorage.getFromId(id)
                    .onItem().transform(stream -> Response.ok(stream)
                            .header("Accept-Ranges", "bytes")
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

        String[] ranges = rangeHeader.replace("bytes=", "").split("-");
        long start = Long.parseLong(ranges[0]);
        long end = (ranges.length > 1 && !ranges[1].isEmpty()) ? Long.parseLong(ranges[1]) : -1;

        return fileStorage.getPartialFromId(id, start, end)
                .onItem().transform(data -> Response.status(206)
                        .entity(data.stream)
                        .header("Accept-Ranges", "bytes")
                        .header("Content-Range", "bytes " + data.start + "-" + data.end + "/" + data.fileLength)
                        .header("Content-Length", data.contentLength)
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
