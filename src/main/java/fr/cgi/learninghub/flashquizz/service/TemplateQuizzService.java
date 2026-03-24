package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.entities.TemplateQuizz;
import fr.cgi.learninghub.flashquizz.helper.SecurityHelper;
import fr.cgi.learninghub.flashquizz.model.quizz.QuizzApiResponse;
import fr.cgi.learninghub.flashquizz.model.template.TemplateQuizzApiResponse;
import fr.cgi.learninghub.flashquizz.repository.TemplateQuizzRepository;
import fr.cgi.learninghub.flashquizz.repository.QuizzRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class TemplateQuizzService {

    @Inject TemplateQuizzRepository templateQuizzRepository;
    @Inject QuizzRepository quizzRepository;
    @Inject QuizzService quizzService;
    @Inject SecurityHelper securityHelper;

    public List<TemplateQuizzApiResponse> getAllTemplates() {
        return templateQuizzRepository.findAllTemplates()
                .stream()
                .map(TemplateQuizzApiResponse::new)
                .toList();
    }

    public long countTemplates() {
        return templateQuizzRepository.countTemplates();
    }

    public TemplateQuizz createTemplate(Quizz quizz, String description) {
        TemplateQuizz template = new TemplateQuizz(quizz, description);
        templateQuizzRepository.persist(template);
        return template;
    }

    public Uni<Void> duplicateTemplate(Long templateQuizzId) {
        TemplateQuizz template = templateQuizzRepository.findByIdOptional(templateQuizzId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        return quizzService.duplicateQuizz(
                template.getQuizz().getId(),
                Optional.of(securityHelper.getCurrentUserId())
        ).replaceWithVoid();
    }
}