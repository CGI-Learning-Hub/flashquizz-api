package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.entities.TemplateQuizz;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
@Transactional
public class TemplateQuizzRepository implements PanacheRepository<TemplateQuizz> {

    public List<TemplateQuizz> findAllTemplates() {
        return find("SELECT t FROM TemplateQuizz t JOIN FETCH t.quizz").list();
    }

    public long countTemplates() {
        return count();
    }

    public boolean existsByQuizzId(Long quizzId) {
        return count("quizz.id", quizzId) > 0;
    }
}