package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.clients.BackChannelClient;
import fr.cgi.learninghub.flashquizz.constant.AppConfig;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;
import java.util.List;

@ApplicationScoped
public class LogoutService {

    private static final Logger log = Logger.getLogger(LogoutService.class);

    private final BackChannelClient backChannelClient;
    private final AppConfig appConfig;

    @Inject
    public LogoutService(@RestClient BackChannelClient backChannelClient,
                         AppConfig appConfig) {
        this.backChannelClient = backChannelClient;
        this.appConfig = appConfig;
    }

    public Uni<Void> triggerBackChannel(String logoutPayload) {
        return processCallBackChannelUrls(resolveAllBackChannelLogoutUrls(), logoutPayload);
    }

    private List<String> resolveAllBackChannelLogoutUrls() {
        return appConfig.getBackChannelLogoutApplications();
    }

    private Uni<Void> processCallBackChannelUrls(List<String> urls, String logoutPayload) {
        if (urls.isEmpty()) {
            return Uni.createFrom().voidItem();
        }
        List<Uni<Response>> calls = urls.stream()
                .map(url ->
                        callBackChannel(url, logoutPayload)
                                .onFailure().invoke(err -> log.errorf("Back-channel call failed for %s, %s", url, err))
                                .onFailure().recoverWithItem(() -> null) // in case of failure, will still keep going
                )
                .toList();
        return Uni.combine()
                .all()
                .unis(calls)
                .discardItems();
    }

    private Uni<Response> callBackChannel(String url, String logoutPayload) {
        return backChannelClient.getBackChannelUrl(url, logoutPayload)
                .onFailure()
                .invoke(err -> log.errorf("Back-channel logout failed for %s : %s", url, err.getMessage()));
    }
}
