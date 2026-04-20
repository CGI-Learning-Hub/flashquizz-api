package fr.cgi.learninghub.flashquizz.initializer;

import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.service.QuizzService;
import fr.cgi.learninghub.flashquizz.service.TemplateQuizzService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class TemplateQuizzInitializerService {

    @Inject TemplateQuizzService templateQuizzService;
    @Inject QuizzService quizzService;

    @Transactional
    public void insertTemplatesIfNeeded() {
        if (templateQuizzService.countTemplates() > 0) return;
        createTemplates();
    }

    private void createTemplates() {
        createTemplate(
                "Template QCM",
                "Un quizz de questions à choix multiples",
                List.of(
                        buildQuestion("Question 1", QuestionType.UNIQUE),
                        buildQuestion("Question 2", QuestionType.MULTIPLE)
                )
        );

        createTemplate(
                "Template Word Cloud",
                "Un quizz de questions ouvertes avec nuage de mots",
                List.of(
                        buildQuestion("Question ouverte 1", QuestionType.WORD_CLOUD),
                        buildQuestion("Question ouverte 2", QuestionType.WORD_CLOUD)
                )
        );
    }

    private void createTemplate(String title, String description, List<Question> questions) {
        Quizz quizz = quizzService.createTemplateQuizz(title, questions);
        templateQuizzService.createTemplate(quizz, description);
    }

    private Question buildQuestion(String title, QuestionType type) {
        Question question = new Question();
        question.setTitle(title)
                .setType(type)
                .setTime(30L)
                .setPoll(false)
                .setScoreable(true)
                .setQuestionText("")
                .setChoices(new ArrayList<>());
        return question;
    }
}