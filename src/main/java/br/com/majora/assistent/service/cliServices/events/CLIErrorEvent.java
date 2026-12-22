package br.com.majora.assistent.service.cliServices.events;

public record CLIErrorEvent(String message) implements CLIEvent {
}
