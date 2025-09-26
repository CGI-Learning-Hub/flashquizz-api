package fr.cgi.learninghub.flashquizz.model.stats;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public class GameUserStatsApiResponse {

    @JsonProperty("nbUsersTotal")
    @NotNull
    private Long nbUsersTotal;

    @JsonProperty("nbUsersResponded")
    @NotNull
    private Long nbUsersResponded;

    @JsonProperty("nbUsersNotResponded")
    @NotNull
    private Long nbUsersNotResponded;

    public GameUserStatsApiResponse() {}

    public GameUserStatsApiResponse(Long total, Long responded, Long notResponded) {
        this.nbUsersTotal = total;
        this.nbUsersResponded = responded;
        this.nbUsersNotResponded = notResponded;
    }

    public Long getNbUsersTotal() {
        return nbUsersTotal;
    }

    public GameUserStatsApiResponse setNbUsersTotal(Long usersTotal) {
        this.nbUsersTotal = usersTotal;
        return this;
    }

    public Long getNbUsersResponded() {
        return nbUsersResponded;
    }
    
    public GameUserStatsApiResponse setNbUsersResponded(Long usersResponded) {
        this.nbUsersResponded = usersResponded;
        return this;
    }

    public Long getNbUsersNotResponded() {
        return nbUsersNotResponded;
    }

    public GameUserStatsApiResponse setNbUsersNotResponded(Long usersNotResponded) {
        this.nbUsersNotResponded = usersNotResponded;
        return this;
    }
}
