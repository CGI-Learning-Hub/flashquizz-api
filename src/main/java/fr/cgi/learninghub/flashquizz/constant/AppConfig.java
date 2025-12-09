package fr.cgi.learninghub.flashquizz.constant;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.cgi.learninghub.flashquizz.exception.AppConfigReadException;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.util.List;


@ApplicationScoped
public class AppConfig {

    private final Logger log = Logger.getLogger(AppConfig.class);

    @ConfigProperty(name = "quarkus.http.body.uploads-directory", defaultValue = "/appli/storage")
    String storagePath;

    @ConfigProperty(name = "back-channel-applications-logout.url" , defaultValue = "[]")
    String backChannelApplicationsUrl;

    private final ObjectMapper mapper = new ObjectMapper();


    public String getStoragePath() {
        return storagePath;
    }

    public List<String> getBackChannelLogoutApplications() {
        try {
            return mapper.readValue(backChannelApplicationsUrl, new TypeReference<>() {});
        } catch (IOException e) {
            log.error("Error parsing JSON for back channel applications url: " + e.getMessage());
            throw new AppConfigReadException("Invalid JSON in flashquizz.back-channel-applications.url");
        }
    }

}
