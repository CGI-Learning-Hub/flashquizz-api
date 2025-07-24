package fr.cgi.learninghub.flashquizz.model.quizz;

import fr.cgi.learninghub.flashquizz.entities.Quizz;

public class QuizzApiResponse extends HomeQuizzApiResponse {

    private String gameActive;

    public QuizzApiResponse(Quizz quizz, int questions, String gameActive) {
      super(quizz, questions);
      this.gameActive = gameActive;
    }

    public QuizzApiResponse(Quizz quizz, String gameActive) {
      super(quizz);
      this.gameActive = gameActive;
    }

    public String getGameActive() {
      return gameActive;
    }

    public void setGameActive(String gameActive) {
      this.gameActive = gameActive;
    }
}
