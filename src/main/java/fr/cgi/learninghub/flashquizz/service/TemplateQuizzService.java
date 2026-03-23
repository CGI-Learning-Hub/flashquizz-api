package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.entities.TemplateQuizz;
import fr.cgi.learninghub.flashquizz.repository.TemplateQuizzRepository;
import fr.cgi.learninghub.flashquizz.repository.QuizzRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
@Transactional
public class TemplateQuizzService {

    @Inject TemplateQuizzRepository templateQuizzRepository;
    @Inject QuizzRepository quizzRepository;
    @Inject QuizzService quizzService;
    @Inject SecurityHelper securityHelper;

    public List<TemplateQuizz> getAllTemplates() {
        return Uni.createFrom().item(templateQuizzRepository.findAllTemplates());
    }

    public long countTemplates() {
        return templateQuizzRepository.countTemplates();
    }

    public TemplateQuizz createTemplate(Quizz quizz, String description) {
        TemplateQuizz template = new TemplateQuizz(quizz, description);
        templateQuizzRepository.persist(template);
        return template;
    }

    public Uni<QuizzApiResponse> duplicateTemplate(Long templateQuizzId) {
        TemplateQuizz template = templateQuizzRepository.findByIdOptional(templateQuizzId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        return quizzService.duplicateQuizz(
                template.getQuizz().getId(),
                Optional.of(securityHelper.getCurrentUserId())
        ).map(QuizzApiResponse::new);
    }
}