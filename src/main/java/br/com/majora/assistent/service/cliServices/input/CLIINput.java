package br.com.majora.assistent.service.cliServices.input;

import org.springframework.stereotype.Service;

@Service
public class CLIINput {
    private final StringBuilder input = new StringBuilder();

    public synchronized void append(String text) {
        input.append(text);
    }

    public synchronized void deleteLastCharacter() {
        if(!input.isEmpty()) {
            input.deleteCharAt(input.length() - 1);
        }
    }

    public synchronized String getInput() {
        return input.toString();
    }

    public synchronized String consumeInput() {
        String message = input.toString();
        input.setLength(0);

        return message;
    }

}
