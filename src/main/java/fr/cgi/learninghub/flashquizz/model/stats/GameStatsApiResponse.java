package fr.cgi.learninghub.flashquizz.model.stats;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public class GameStatsApiResponse {

    @JsonProperty("nbGameTotal")
    @NotNull
    private Long nbGameTotal;

    @JsonProperty("nbGameAtLeastOneUser")
    @NotNull
    private Long nbGameAtLeastOneUser;

    public GameStatsApiResponse() {}

    public GameStatsApiResponse(Long nbGameTotal, Long nbGameAtLeastOneUser) {
        this.nbGameTotal = nbGameTotal;
        this.nbGameAtLeastOneUser = nbGameAtLeastOneUser;
    }

    public Long getNbGameTotal() {
        return nbGameTotal;
    }

    public GameStatsApiResponse setNbGameTotal(Long v) {
        this.nbGameTotal = v;
        return this;
    }

    public Long getNbGameAtLeastOneUser() {
        return nbGameAtLeastOneUser;
    }

    public GameStatsApiResponse setNbGameAtLeastOneUser(Long v) {
        this.nbGameAtLeastOneUser = v;
        return this;
    }
}

