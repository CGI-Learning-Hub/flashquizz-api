package fr.cgi.learninghub.flashquizz.model;


import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.enums.DisplayRanking;
import fr.cgi.learninghub.flashquizz.enums.NbOfWinnersDisplayed;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "CreateQuizz object representing the data sent to the route POST /quizz")
public class CreateQuizzBody {

    @JsonProperty("title")
    @NotNull
    private String title;

    @JsonProperty("image")
    @NotNull
    @NotEmpty
    private String image;

    @JsonProperty("public")
    @NotNull
    private boolean isPublic;

    @JsonProperty("display_ranking")
    @NotNull
    private DisplayRanking displayRanking;

    @JsonProperty("nb_winners_displayed")
    @NotNull
    private NbOfWinnersDisplayed nbOfWinnersDisplayed;

    public CreateQuizzBody setTitle(String title) {
        this.title = title;
        return this;
    }

    public CreateQuizzBody setImage(String image) {
        this.image = image;
        return this;
    }

    public CreateQuizzBody setPublic(boolean aPublic) {
        isPublic = aPublic;
        return this;
    }

    public CreateQuizzBody setDisplayRanking(String displayRanking) {
        this.displayRanking = DisplayRanking.fromValue(displayRanking);
        return this;
    }

    public CreateQuizzBody setNbOfWinnersDisplayed(String nbOfWinnersDisplayed) {
        this.nbOfWinnersDisplayed = NbOfWinnersDisplayed.fromValue(nbOfWinnersDisplayed);
        return this;
    }

    public String getTitle() {
        return title;
    }

    public String getImage() {
        return image;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public DisplayRanking getDisplayRanking() {
        return displayRanking;
    }

    public NbOfWinnersDisplayed getNbOfWinnersDisplayed() {
        return nbOfWinnersDisplayed;
    }
}
