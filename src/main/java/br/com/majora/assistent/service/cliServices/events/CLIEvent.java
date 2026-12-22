package br.com.majora.assistent.service.cliServices.events;

public sealed interface CLIEvent permits CLIMessageEvent, CLIExitEvent, CLIResponseEvent, CLIProcessingEvent, CLIErrorEvent {
}
