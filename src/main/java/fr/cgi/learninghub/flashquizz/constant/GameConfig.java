package fr.cgi.learninghub.flashquizz.constant;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GameConfig {

    @ConfigProperty(name = "flashquizz.game.transition-time", defaultValue = "3000")
    Long transitionTime;

    public Long getTransitionTime() {
        return transitionTime;
    }
}