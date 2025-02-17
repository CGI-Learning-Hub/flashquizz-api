package fr.cgi.learninghub.flashquizz.service;


import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.exception.choice.CreateChoiceException;
import fr.cgi.learninghub.flashquizz.helper.UniFailureHelper;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceRequest;
import fr.cgi.learninghub.flashquizz.repository.ChoiceRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

@Transactional
@ApplicationScoped
public class ChoiceService {

    @Inject
    ChoiceRepository choiceRepository;

    @Inject
    QuestionService questionService;


    private static final Logger log = Logger.getLogger(ChoiceService.class);

    public Uni<Choice> createChoice(CreateChoiceRequest createQuestionBody, Long quizzId, Long questionId) {
        return questionService.getQuestionById(quizzId, questionId)
                .chain(question -> Uni.createFrom().item(new Choice(createQuestionBody,  question)))
                .flatMap(this::createChoiceEntity);
    }

    private Uni<Choice> createChoiceEntity(Choice choice){
        return choiceRepository.createChoice(choice)
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "createChoiceEntity",
                                "Failed to create question choice",
                                new CreateChoiceException()
                        )
                );
    }


}
