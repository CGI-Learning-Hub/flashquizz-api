package fr.cgi.learninghub.flashquizz.model.quizz;


import fr.cgi.learninghub.flashquizz.enums.DisplayRanking;
import fr.cgi.learninghub.flashquizz.enums.NbOfWinnersDisplayed;
import fr.cgi.learninghub.flashquizz.model.FileMetadata;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

@Schema(description = "Represents the request payload for creating a new quizz, including all required data for quizz initialization.")
public class CreateQuizzRequest {

    @RestForm("title")
    @PartType("text/plain")
    @NotNull
    private String title;

    @RestForm("image")
    @PartType(MediaType.APPLICATION_OCTET_STREAM)
    private FileUpload image;

    @RestForm("public")
    @PartType("text/plain")
    @NotNull
    private boolean isPublic;

    @RestForm("displayRanking")
    @PartType("text/plain")
    @NotNull
    private DisplayRanking displayRanking;

    @RestForm("nbOfWinnersDisplayed")
    @PartType("text/plain")
    @NotNull
    private NbOfWinnersDisplayed nbOfWinnersDisplayed;

    public FileUpload getImage() {
        return image;
    }

    public FileMetadata getImageMetadata(){
        return new FileMetadata(image);
    }

    public void setImage(FileUpload image) {
        this.image = image;
    }

    public CreateQuizzRequest setTitle(String title) {
        this.title = title;
        return this;
    }

    public CreateQuizzRequest setPublic(boolean aPublic) {
        isPublic = aPublic;
        return this;
    }

    public CreateQuizzRequest setDisplayRanking(String displayRanking) {
        this.displayRanking = DisplayRanking.fromValue(displayRanking);
        return this;
    }

    public CreateQuizzRequest setNbOfWinnersDisplayed(String nbOfWinnersDisplayed) {
        this.nbOfWinnersDisplayed = NbOfWinnersDisplayed.fromValue(nbOfWinnersDisplayed);
        return this;
    }

    public String getTitle() {
        return title;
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
