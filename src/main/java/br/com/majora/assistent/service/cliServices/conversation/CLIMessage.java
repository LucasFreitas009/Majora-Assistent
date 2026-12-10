package br.com.majora.assistent.service.cliServices.conversation;

public record CLIMessage(Author author, String content) {

    public enum Author {
        USER,
        MAJORA
    }
}
