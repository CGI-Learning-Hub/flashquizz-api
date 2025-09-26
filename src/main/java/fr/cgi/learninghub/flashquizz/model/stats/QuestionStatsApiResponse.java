package fr.cgi.learninghub.flashquizz.model.stats;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Question statistics")
public class QuestionStatsApiResponse {
    public long nbQuestionTotal;
    public long nbQuestionActive;
    public long nbQuestionDeleted;
    public double nbQuestionAvgPerQuizz;

    public QuestionStatsApiResponse(long total, long active, long deleted, double avgPerQuizz) {
        this.nbQuestionTotal = total;
        this.nbQuestionActive = active;
        this.nbQuestionDeleted = deleted;
        this.nbQuestionAvgPerQuizz = avgPerQuizz;
    }
}
