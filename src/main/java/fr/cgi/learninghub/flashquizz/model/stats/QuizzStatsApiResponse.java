package fr.cgi.learninghub.flashquizz.model.stats;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Quizz statistics")
public class QuizzStatsApiResponse {
    public long nbQuizTotal;
    public long nbQuizPrivate;
    public long nbQuizPublic;
    public long nbQuizDeleted;

    public QuizzStatsApiResponse(long total, long priv, long pub, long deleted) {
        this.nbQuizTotal = total;
        this.nbQuizPrivate = priv;
        this.nbQuizPublic = pub;
        this.nbQuizDeleted = deleted;
    }
}

