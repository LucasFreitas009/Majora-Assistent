package br.com.majora.assistent.service.cliServices.configurations;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

public record CLIConfiguration(Profile profile, InteractionMode interactionMode, String model) {

    public enum Profile {
        BASIC,
        MEMORY
    }

    public enum InteractionMode {
        CHAT,
        VOICE
    }
}
