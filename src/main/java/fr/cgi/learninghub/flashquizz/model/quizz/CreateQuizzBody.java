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

@Schema(description = "CreateQuizz object representing the data sent to the route POST /quizz")
public class CreateQuizzBody {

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

    public CreateQuizzBody setTitle(String title) {
        this.title = title;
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
