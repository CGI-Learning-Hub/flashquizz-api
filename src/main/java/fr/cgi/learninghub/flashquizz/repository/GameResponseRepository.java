package fr.cgi.learninghub.flashquizz.repository;

import java.util.List;

import fr.cgi.learninghub.flashquizz.entities.GameResponse;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class GameResponseRepository implements PanacheRepository<GameResponse> {
 public GameResponse createGameResponse(GameResponse gameResponse) {
    persistAndFlush(gameResponse);
    return gameResponse;
  }

  public List<GameResponse> getResponses(Long gameQuestionId) {
    return find("gameQuestion.id", gameQuestionId).list();
  }

  public GameResponse getResponseByUserId(Long gameQuestionId, Long userId) {
    if (gameQuestionId == null || userId == null) return null;

    return find("""
        select distinct gr
        from GameResponse gr
        left join fetch gr.choices
        where gr.gameQuestion.id = ?1 and gr.gameUser.id = ?2
        """,
        gameQuestionId, userId
    )
    .singleResultOptional()
    .orElse(null);
  }
}
