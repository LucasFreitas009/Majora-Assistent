package br.com.majora.assistent.service.cliServices.events;

public record CLIProcessingEvent(boolean processing) implements CLIEvent {
}
