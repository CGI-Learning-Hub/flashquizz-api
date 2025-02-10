package fr.cgi.learninghub.flashquizz.helper;

import fr.cgi.learninghub.flashquizz.entities.Authorizable;
import fr.cgi.learninghub.flashquizz.exception.UnauthorizedException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;


@RequestScoped
public class SecurityHelper {

    @Inject
    JsonWebToken jwt;

    /**
     * Retrieves the ID of the currently authenticated user.
     *
     * @return the user ID from the JWT
     */
    public String getCurrentUserId() {
        return jwt.getSubject();
    }

    /**
     * Checks if the current user is the owner of the given resource.
     * Throws an exception if the user is not authorized.
     *
     * @param resource the resource to check ownership against
     * @param <T>      the type of the resource, which must implement {@link Authorizable}
     * @throws UnauthorizedException if the user is not the owner
     */
    public <T extends Authorizable> void checkOwnership(T resource) {
        if (resource == null || !getCurrentUserId().equals(resource.getAuthorId())) {
            throw new UnauthorizedException();
        }
    }
}
