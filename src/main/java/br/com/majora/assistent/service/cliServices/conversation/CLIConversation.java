package br.com.majora.assistent.service.cliServices.conversation;

import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
import org.jline.utils.AttributedString;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CLIConversation {
    private final List<CLIMessage> messages = new ArrayList<>();

    public synchronized void addUserMessage(String message) {
        messages.add(new CLIMessage(CLIMessage.Author.USER, message));
    }

    public synchronized void addMajoraMessage(String message) {
        messages.add(new CLIMessage(CLIMessage.Author.MAJORA, message));
    }

    public synchronized List<CLIMessage> getMessages() {
        return List.copyOf(messages);
    }

    public synchronized List<AttributedString> formatMessages(int terminalWidth) {
        List<AttributedString> formattedMessages = new ArrayList<>();

        for(CLIMessage message : getMessages()) {
            AttributedStringBuilder line = new AttributedStringBuilder();

            if(message.author() == CLIMessage.Author.USER) {
                line.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.GREEN).bold());
                line.append("  VOCÊ");
            } else {
                line.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.CYAN).bold());
                line.append("  MAJORA");
            }

            formattedMessages.add(line.toAttributedString());

            List<String> wrappedLines = wrapText(message.content(), terminalWidth - 2);

            for(String wrappedLine : wrappedLines) {
                line = new AttributedStringBuilder();

                line.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.WHITE));
                line.append(" " + wrappedLine);

                formattedMessages.add(line.toAttributedString());
            }

            formattedMessages.add(new AttributedString(" "));
        }

        return formattedMessages;
    }

    private List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder currentLine = new StringBuilder();

        String[] words = text.split(" ");

        for(String word : words) {
            if(currentLine.isEmpty()) {
                currentLine.append(word);
            } else if(currentLine.length() + 1 + word.length() <= maxWidth) {
                currentLine.append(" ").append(word);
            } else {
                lines.add(currentLine.toString());

                currentLine.setLength(0);
                currentLine.append(word);
            }
        }

        if(!currentLine.isEmpty()) {
            lines.add(currentLine.toString());
        }

        return lines;
    }

}
