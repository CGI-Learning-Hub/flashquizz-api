package fr.cgi.learninghub.flashquizz.resource;

import fr.cgi.learninghub.flashquizz.service.StatisticsService;
import fr.cgi.learninghub.flashquizz.util.DateRange;
import io.quarkus.security.Authenticated;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/stats")
@Tag(name = "Statistics", description = "This API is used to provides statistics API points")
@OpenAPIDefinition(
        info = @Info(
                title = "Statistics API",
                version = "1.0.0",
                description = "This API is used to provides statistics API points"
        )
)
@Transactional
@Authenticated
@RequestScoped
public class StatisticsResource {

    @Inject
    StatisticsService statisticsService;

    @GET
    @Path("/games")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> gameCreatedWithOneGameUser(
            @QueryParam("startDate") String startDate,
            @QueryParam("endDate") String endDate
    ) {
        DateRange dr = DateRange.parse(startDate, endDate);
        return statisticsService.getGameCreatedWithOneGameUser(dr.start(), dr.end());
    }

    @GET
    @Path("/game-users")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> gameUsersResponded(
            @QueryParam("startDate") String startDate,
            @QueryParam("endDate") String endDate
    ) {
        DateRange dr = DateRange.parse(startDate, endDate);
        return statisticsService.getGameUsersHaveResponded(dr.start(), dr.end());
    }

    @GET
    @Path("/quizz")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> quizzStats(
            @QueryParam("startDate") String startDate,
            @QueryParam("endDate") String endDate
    ) {
        DateRange dr = DateRange.parse(startDate, endDate);
        return statisticsService.getQuizzStats(dr.start(), dr.end());
    }

    @GET
    @Path("/questions")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> questionStats(
            @QueryParam("startDate") String startDate,
            @QueryParam("endDate") String endDate
    ) {
        DateRange dr = DateRange.parse(startDate, endDate);
        return statisticsService.getQuestionStats(dr.start(), dr.end());
    }
}
