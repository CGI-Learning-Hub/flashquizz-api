package fr.cgi.learninghub.flashquizz.service;


import fr.cgi.learninghub.flashquizz.repository.FileStorage;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class FilesService {

    private final FileStorage fileStorage;

    @Inject
    public FilesService(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }



}
