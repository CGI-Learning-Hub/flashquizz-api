package fr.cgi.learninghub.flashquizz.model.question;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;

@Schema(description="Represents the request payload to order a question.")
public class OrderQuestionRequest {

    @RestForm("orderNum")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("orderNum")
    private Long orderNum;

    public Long getOrderNum() {
        return orderNum;
    }

    public OrderQuestionRequest setOrderNum(Long orderNum) {
        this.orderNum = orderNum;
        return this;
    }
}
