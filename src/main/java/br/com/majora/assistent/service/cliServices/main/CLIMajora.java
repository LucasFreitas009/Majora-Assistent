package br.com.majora.assistent.service.cliServices.main;

import br.com.majora.assistent.service.cliServices.conversation.CLIConversation;
import br.com.majora.assistent.service.cliServices.display.CLIDisplay;
import br.com.majora.assistent.service.cliServices.events.CLIEvent;
import br.com.majora.assistent.service.cliServices.events.CLIEventQueue;
import br.com.majora.assistent.service.cliServices.events.CLIExitEvent;
import br.com.majora.assistent.service.cliServices.events.CLIMessageEvent;
import org.springframework.stereotype.Service;

@Service
public class CLIMajora {
    private final CLIDisplay display;
    private final CLIConversation conversation;
    private final CLIEventQueue eventQueue;

    public CLIMajora(CLIDisplay display, CLIConversation conversation, CLIEventQueue eventQueue) {
        this.display = display;
        this.conversation = conversation;
        this.eventQueue = eventQueue;
    }

    public boolean processNextEvent() throws InterruptedException {
        CLIEvent event = eventQueue.consume();

        return switch (event) {
            case CLIMessageEvent messageEvent -> {
                conversation.addUserMessage(messageEvent.message());
                display.render();
                yield true;
            }

            case CLIExitEvent ignored -> false;
        };
    }

    public void start() {
        display.render();
        display.startKeyboardInput();

        try {
            eventLoop();
        } finally {
            display.shutdown();
        }
    }

    private void eventLoop() {
        boolean running = true;

        while(running) {
            try {
                running = processNextEvent();

            } catch(InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }
}
