package fr.cgi.learninghub.flashquizz.initializer;

import fr.cgi.learninghub.flashquizz.constant.AppConfig;
import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.resolver.HibernateSchemaTenantResolver;
import fr.cgi.learninghub.flashquizz.service.MigrationService;
import fr.cgi.learninghub.flashquizz.service.QuizzService;
import fr.cgi.learninghub.flashquizz.service.TemplateQuizzService;
import io.quarkus.runtime.StartupEvent;
import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jboss.logging.Logger;

@ApplicationScoped
public class QuizTemplateInitializer {

    private static final Logger log = Logger.getLogger(QuizTemplateInitializer.class);

    @Inject @PersistenceUnitExtension HibernateSchemaTenantResolver tenantResolver;
    @Inject TemplateQuizzService templateQuizzService;
    @Inject QuizzService quizzService;
    @Inject AppConfig appConfig;

    @ConfigProperty(name = "flashquizz.tenant.mapping")
    Optional<String> rawMapping;

    void onStart(@Observes StartupEvent event) {
        if (rawMapping.isEmpty()) return;

        for (String entry : rawMapping.get().split(",")) {
            String[] parts = entry.split("=");
            if (parts.length != 2) continue;
            String tenantId = parts[1].trim();
            try {
                tenantResolver.setThreadLocalTenant(tenantId);
                insertTemplatesIfNeeded();
            } finally {
                tenantResolver.clearThreadLocalTenant();
            }
        }
    }

    @Transactional
    void insertTemplatesIfNeeded() {
        if (templateQuizzService.countTemplates() > 0) return;
        createTemplates();
    }

    private void createTemplates() {
        createTemplate(
                "Modèle quizz de culture générale",
                "Un exemple de quizz de culture générale avec différents types de question",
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
                        ), "/static/stub.png"),
                        buildQuestionAdvanced("Sciences", QuestionType.UNIQUE, "Quel est l'os le plus long du corps humain ?", List.of(
                                new Choice("Humérus", true),
                                new Choice("Tibia", false),
                                new Choice("Fémur", false)
                        ), "/static/stub.png"),
                        buildQuestionAdvanced("Le fémur", QuestionType.PRESENTATION, "", new ArrayList<>(),
                                "/static/stub.png"),
                        buildQuestionAdvanced("Géographie", QuestionType.UNIQUE, "À quel pays appartient ce drapeau ?", List.of(
                                new Choice("Grèce", false),
                                new Choice("Finlande", true),
                                new Choice("Écosse", false)
                        ), "/static/stub.png"),
                        buildQuestionAdvanced("Sciences", QuestionType.BOOLEAN, "Vrai ou faux : Il y a plus de volcans sous l'eau que sur la terre ferme.", List.of(
                                new Choice("Vrai", true),
                                new Choice("Faux", false)
                        ), "/static/stub.png"),
                        buildQuestionAdvanced("Logique", QuestionType.UNIQUE, "Quel nombre complète la suite : 2 – 4 – 8 – 16 – ?", List.of(
                                new Choice("18", false),
                                new Choice("20", false),
                                new Choice("24", false),
                                new Choice("32", true)
                        ), "/static/stub.png"),
                        buildQuestionAdvanced("Sciences", QuestionType.MULTIPLE, "Quelles planètes sont dites \"gazeuses\" ?", List.of(
                                new Choice("Mercure", false),
                                new Choice("Jupiter", true),
                                new Choice("Saturne", true),
                                new Choice("Uranus", true)
                        ), "/static/stub.png"),
                        buildQuestionAdvanced("Géographie", QuestionType.UNIQUE, "Dans quel pays peut-on visiter le Machu Picchu ?", List.of(
                                new Choice("Pérou", true),
                                new Choice("Bolivie", false),
                                new Choice("Argentine", false)
                        ), "/static/stub.png")
                )
        );

        createTemplate(
                "Template Word Cloud",
                "Un quizz de questions ouvertes avec nuage de mots",
                List.of(
                        buildQuestionBasic("Question ouverte 1", QuestionType.WORD_CLOUD, "Alors, que pensez vous?"),
                        buildQuestionBasic("Question ouverte 2", QuestionType.WORD_CLOUD, "Que vous inspirent les choses?")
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

    private Question buildQuestionAdvanced(String title, QuestionType type, String questionText, List<Choice> choices, String resourceImagePath) {
        String mediaFile = resourceImagePath != null ? copyTemplateImage(resourceImagePath) : null;
        Question question = new Question();
        question.setTitle(title)
                .setType(type)
                .setTime(30L)
                .setPoll(false)
                .setScoreable(true)
                .setQuestionText(questionText)
                .setChoices(choices)
                .setMediaFile(mediaFile)
                .setMediaType(mediaFile != null ? "image/jpeg" : null);
        return question;
    }

    private String copyTemplateImage(String resourcePath) {
        try {
            InputStream imageStream = getClass().getResourceAsStream(resourcePath);
            if (imageStream == null) {
                log.warn(String.format("[Flashquizz@%s::copyTemplateImage] Template image not found: %s", this.getClass().getSimpleName(), resourcePath));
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
            log.error(String.format("[Flashquizz@%s::copyTemplateImage] Failed to copy template image: %s", this.getClass().getSimpleName(), e));
            return null;
        }
    }
}