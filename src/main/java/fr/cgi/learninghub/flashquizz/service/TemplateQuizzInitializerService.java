package fr.cgi.learninghub.flashquizz.initializer;

import fr.cgi.learninghub.flashquizz.constant.AppConfig;
import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.service.QuizzService;
import fr.cgi.learninghub.flashquizz.service.TemplateQuizzService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.jboss.logging.Logger;

@ApplicationScoped
public class TemplateQuizzInitializerService {

    private static final Logger log = Logger.getLogger(QuizTemplateInitializer.class);

    @Inject TemplateQuizzService templateQuizzService;
    @Inject QuizzService quizzService;
    @Inject AppConfig appConfig;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void insertTemplatesIfNeeded() {
        if (templateQuizzService.countTemplates() > 0) return;
        createTemplates();
    }

    private void createTemplates() {
        createTemplate(
                "Modèle quiz de culture générale",
                "Un exemple de quiz de culture générale avec différents types de question",
                List.of(
                        buildQuestionBasic("Avant de commencer", QuestionType.PRESENTATION, "Bienvenue sur votre modèle de quiz ! \n" +
                                "\n" +
                                "Parcourez les questions existantes, modifiez-les selon vos besoins et ajoutez-en pour compléter\n" +
                                "ce quiz !"),
                        buildQuestionAdvanced("Géographie", QuestionType.UNIQUE, "Dans quel département se trouve la ville de Bordeaux ?", List.of(
                                new Choice("Gers", false),
                                new Choice("Gironde", true),
                                new Choice("Hérault", false),
                                new Choice("Landes", false)
                        ), "/static/culture_q3.png"),
                        buildQuestionAdvanced("Sciences", QuestionType.UNIQUE, "Quel est l'os le plus long du corps humain ?", List.of(
                                new Choice("Humérus", true),
                                new Choice("Tibia", false),
                                new Choice("Fémur", false)
                        ), "/static/culture_q4.png"),
                        buildQuestionAdvanced("Le fémur", QuestionType.PRESENTATION, "", new ArrayList<>(),
                                "/static/culture_q5.gif"),
                        buildQuestionAdvanced("Géographie", QuestionType.UNIQUE, "À quel pays appartient ce drapeau ?", List.of(
                                new Choice("Grèce", false),
                                new Choice("Finlande", true),
                                new Choice("Écosse", false)
                        ), "/static/culture_q6.png"),
                        buildQuestionAdvanced("Sciences", QuestionType.BOOLEAN, "Vrai ou faux : Il y a plus de volcans sous l'eau que sur la terre ferme.", List.of(
                                new Choice("Vrai", true),
                                new Choice("Faux", false)
                        ), null),
                        buildQuestionAdvanced("Logique", QuestionType.UNIQUE, "Quel nombre complète la suite : 2 – 4 – 8 – 16 – ?", List.of(
                                new Choice("18", false),
                                new Choice("20", false),
                                new Choice("24", false),
                                new Choice("32", true)
                        ), "/static/culture_q8.png"),
                        buildQuestionAdvanced("Sciences", QuestionType.MULTIPLE, "Quelles planètes sont dites \"gazeuses\" ?", List.of(
                                new Choice("Mercure", false),
                                new Choice("Jupiter", true),
                                new Choice("Saturne", true),
                                new Choice("Uranus", true)
                        ), "/static/culture_q9.png"),
                        buildQuestionAdvanced("Géographie", QuestionType.UNIQUE, "Dans quel pays peut-on visiter le Machu Picchu ?", List.of(
                                new Choice("Pérou", true),
                                new Choice("Bolivie", false),
                                new Choice("Argentine", false)
                        ), "/static/culture_q10.png")
                )
        );

        createTemplate(
                "Modèle sondage",
                "Un exemple de quizz de de sondage",
                List.of(
                        buildPollQuestionAdvanced("Transport", QuestionType.MULTIPLE, "Quel(s) moyen(s) de transport utilisez-vous pour les trajets quotidiens vers l'établissement ?", List.of(
                                new Choice("Voiture", false),
                                new Choice("Transports en communs", false),
                                new Choice("Vélo", false),
                                new Choice("Marche", false),
                                new Choice("Autre", false)
                        ), "/static/sondage_q2.png"),
                        buildPollQuestionAdvanced("Expression orale", QuestionType.UNIQUE, "Es-tu à l'aise pour prendre la parole en classe ?", List.of(
                                new Choice("Oui, très à l'aise", false),
                                new Choice("Plutôt à l'aise", false),
                                new Choice("Un peu stressé(e)", false),
                                new Choice("Très stressé(e)", false)
                        ), "/static/sondage_q3.png"),
                        buildPollQuestionAdvanced("VOTE", QuestionType.BOOLEAN, "Je préfère travailler en groupe plutôt que seul.e", List.of(
                                new Choice("Vrai", false),
                                new Choice("Faux", false)
                        ), null),
                        buildPollQuestionAdvanced("Dilemme", QuestionType.UNIQUE, "Tu préfères…", List.of(
                                new Choice("Avoir un contrôle surprise… mais vraiment facile", false),
                                new Choice("Avoir un contrôle prévu… mais un peu plus difficile", false)
                        ),
                            null),
                        buildQuestionAdvanced("Regardez attentivement", QuestionType.PRESENTATION, "", new ArrayList<>(),
                                "/static/sondage_q6.mp4"),
                        buildPollQuestionAdvanced("Par rapport à la vidéo précédente", QuestionType.WORD_CLOUD, "Ecrivez ce que la vidéo vous a évoqué.", new ArrayList<>(),
                                null),
                        buildPollQuestionAdvanced("Planification", QuestionType.MULTIPLE, "Quelles disponibilités avez-vous pour organiser notre point mensuel ?", List.of(
                                new Choice("Lundis", false),
                                new Choice("Mardis", false),
                                new Choice("Mercredis", false),
                                new Choice("Jeudis", false),
                                new Choice("Vendredis", false)
                        ), null)
                )
        );
    }

    private void createTemplate(String title, String description, List<Question> questions) {
        Quizz quizz = quizzService.createTemplateQuizz(title, questions);
        templateQuizzService.createTemplate(quizz, description);
    }

    private Question buildQuestionBasic(String title, QuestionType type, String questionText) {
        Question question = new Question();
        question.setTitle(title)
                .setType(type)
                .setTime(30L)
                .setPoll(false)
                .setScoreable(true)
                .setQuestionText(questionText)
                .setChoices(new ArrayList<>());
        return question;
    }

    private Question buildQuestionAdvanced(String title, QuestionType type, String questionText, List<Choice> choices, String resourcePath) {
        String mediaFile = resourcePath != null ? copyTemplateResource(resourcePath) : null;
        Question question = new Question();
        question.setTitle(title)
                .setType(type)
                .setTime(30L)
                .setPoll(false)
                .setScoreable(true)
                .setQuestionText(questionText)
                .setChoices(choices)
                .setMediaFile(mediaFile)
                .setMediaType(mediaFile != null ? resolveMediaType(resourcePath) : null);
        return question;
    }

    private Question buildPollQuestionAdvanced(String title, QuestionType type, String questionText, List<Choice> choices, String resourcePath) {
        String mediaFile = resourcePath != null ? copyTemplateResource(resourcePath) : null;
        Question question = new Question();
        question.setTitle(title)
                .setType(type)
                .setTime(30L)
                .setPoll(true)
                .setScoreable(false)
                .setQuestionText(questionText)
                .setChoices(choices)
                .setMediaFile(mediaFile)
                .setMediaType(mediaFile != null ? resolveMediaType(resourcePath) : null);
        return question;
    }

    private String copyTemplateResource(String resourcePath) {
        try {
            InputStream imageStream = getClass().getResourceAsStream(resourcePath);
            if (imageStream == null) {
                log.warn(String.format("[Flashquizz@%s::copyTemplateResource] Template image not found: %s", this.getClass().getSimpleName(), resourcePath));
                return null;
            }
            String fileName = "template_" + resourcePath.substring(resourcePath.lastIndexOf("/") + 1);
            Path destination = Path.of(appConfig.getStoragePath(), fileName);

            if (Files.exists(destination)) {
                return fileName;
            }

            Files.createDirectories(destination.getParent());
            Files.copy(imageStream, destination);
            return fileName;
        } catch (IOException e) {
            log.error(String.format("[Flashquizz@%s::copyTemplateResource] Failed to copy template image: %s", this.getClass().getSimpleName(), e));
            return null;
        }
    }

    private String resolveMediaType(String resourcePath) {
        if (resourcePath == null) return null;
        if (resourcePath.endsWith(".mp4")) return "video/mp4";
        if (resourcePath.endsWith(".png")) return "image/png";
        if (resourcePath.endsWith(".gif")) return "image/gif";
        return "image/jpeg";
    }

}