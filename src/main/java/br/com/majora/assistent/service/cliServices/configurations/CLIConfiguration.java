package br.com.majora.assistent.service.cliServices.configurations;

public record CLIConfiguration(Profile profile, InteractionMode interactionMode, String model, InstallationOptions installacionOptions) {

    public enum Profile {
        BASIC,
        MEMORY
    }

    public enum InteractionMode {
        CHAT,
        VOICE
    }

    public record InstallationOptions(boolean installOllama, boolean installModel, boolean installVosk) {

    }
}
