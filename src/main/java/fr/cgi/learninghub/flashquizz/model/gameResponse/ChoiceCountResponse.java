package fr.cgi.learninghub.flashquizz.model.gameResponse;

import com.fasterxml.jackson.annotation.JsonProperty;

import fr.cgi.learninghub.flashquizz.entities.Choice;
import jakarta.validation.constraints.NotNull;

public class ChoiceCountResponse {
  @JsonProperty("choice")
  @NotNull
  private Choice choice;

  @JsonProperty("count")
  @NotNull
  private Integer count;

  public ChoiceCountResponse(Choice choice, Integer count) {
    this.setChoice(choice)
        .setCount(count);
  }

  public @NotNull Choice getChoice() {
    return choice;
  }

  public ChoiceCountResponse setChoice(@NotNull Choice choice) {
    this.choice = choice;
    return this;
  }

  public @NotNull Integer getCount() {
    return count;
  }

  public ChoiceCountResponse setCount(@NotNull Integer count) {
    this.count = count;
    return this;
  }
}
