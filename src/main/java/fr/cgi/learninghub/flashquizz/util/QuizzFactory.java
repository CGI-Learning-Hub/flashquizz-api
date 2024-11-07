package fr.cgi.learninghub.flashquizz.util;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.model.CreateQuizzBody;

public class QuizzFactory {

    public static Quizz fromCreateQuizzBody(CreateQuizzBody createQuizzBody){
        Quizz quizz = new Quizz();

        quizz.setTitle(createQuizzBody.getTitle());
        quizz.setImage(createQuizzBody.getImage());
        quizz.setPublic(createQuizzBody.isPublic());
        quizz.setDisplayRanking(createQuizzBody.getDisplayRanking());
        quizz.setNbOfWinnersDisplayed(createQuizzBody.getNbOfWinnersDisplayed());
        quizz.setAuthorId("test");
        quizz.setDeleted(false);
        quizz.setRealmId(Long.parseLong("3"));

        return quizz;
    }

}
