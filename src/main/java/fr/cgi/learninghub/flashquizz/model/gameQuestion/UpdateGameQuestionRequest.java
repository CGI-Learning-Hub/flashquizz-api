package fr.cgi.learninghub.flashquizz.model.gameQuestion;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Schema(description = "Represents the request payload for updating game question details, with optional fields to allow partial updates.")
public class UpdateGameQuestionRequest {
    @JsonProperty("beginDate")
    private Optional<Instant> beginDate = Optional.empty();

    @JsonProperty("orderNum")
    private Optional<Long> orderNum = Optional.empty();

    public UpdateGameQuestionRequest() {}

    public UpdateGameQuestionRequest(Date beginDate, Date orderNum) {}

    public Optional<Instant> getBeginDate() {
        return beginDate;
    }

    public UpdateGameQuestionRequest setBeginDate(Optional<Instant> beginDate) {
        this.beginDate = beginDate;
        return this;
    }

    public Optional<Long> getOrderNum() {
        return orderNum;
    }

    public UpdateGameQuestionRequest setOrderNum(Optional<Long> orderNum) {
        this.orderNum = orderNum;
        return this;
    }
}
