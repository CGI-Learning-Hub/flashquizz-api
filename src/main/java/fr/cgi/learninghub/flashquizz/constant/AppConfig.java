package fr.cgi.learninghub.flashquizz.constant;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;


@ApplicationScoped
public class AppConfig {

    @ConfigProperty(name = "quarkus.http.body.uploads-directory", defaultValue = "/appli/storage")
    String storagePath;


    public String getStoragePath() {
        return storagePath;
    }

}
