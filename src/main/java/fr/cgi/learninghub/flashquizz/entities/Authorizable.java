package fr.cgi.learninghub.flashquizz.entities;

/**
 * Interface for entities that have an owner.
 * Used to verify if the requesting user is the resource owner.
 */
public interface Authorizable {
    /**
     * Returns the ID of the resource owner.
     *
     * @return the owner's ID
     */
    String getAuthorId();
}
