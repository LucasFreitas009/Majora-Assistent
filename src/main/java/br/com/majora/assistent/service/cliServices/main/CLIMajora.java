package br.com.majora.assistent.service.cliServices.main;

import br.com.majora.assistent.service.cliServices.configurations.CLIConfiguration;
import br.com.majora.assistent.service.cliServices.conversation.CLIConversation;
import br.com.majora.assistent.service.cliServices.display.CLIDisplay;
import br.com.majora.assistent.service.cliServices.events.*;
import br.com.majora.assistent.service.majoraClient.MajoraDecision;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class CLIMajora {
    private final CLIDisplay display;
    private final CLIConversation conversation;
    private final CLIEventQueue eventQueue;
    private final CLIConfiguration configurations;

    private final MajoraDecision majoraDecision;

    private final ExecutorService processingExecutor = Executors.newSingleThreadExecutor();

    public CLIMajora(CLIDisplay display, CLIConversation conversation, CLIEventQueue eventQueue, MajoraDecision majoraDecision, CLIConfiguration configurations) {
        this.display = display;
        this.conversation = conversation;
        this.eventQueue = eventQueue;
        this.majoraDecision = majoraDecision;
        this.configurations = configurations;
    }

    public boolean processNextEvent() throws InterruptedException {
        CLIEvent event = eventQueue.consume();

        return switch (event) {
            case CLIMessageEvent messageEvent -> {
                display.setErrorMessage(null);

                conversation.addUserMessage(messageEvent.message());
                display.render();

                processMessage(messageEvent.message());

                yield true;
            }

            case CLIResponseEvent responseEvent -> {
                conversation.addMajoraMessage(responseEvent.message());
                display.render();
                yield true;
            }

            case CLIProcessingEvent processingEvent -> {
                display.setProcessing(processingEvent.processing());
                display.render();
                yield true;
            }

            case CLIErrorEvent errorEvent -> {
                display.setErrorMessage(errorEvent.message());
                display.render();
                yield true;
            }

            case CLIExitEvent ignored -> false;
        };
    }

    public void start() {
        display.initializeTerminal();
        display.render();
        display.startKeyboardInput();

        try {
            eventLoop();
        } finally {
            processingExecutor.shutdownNow();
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

    private void simulateProcessing(String message) {
        processingExecutor.submit(() -> {
            eventQueue.publish(new CLIProcessingEvent(true));

            try {
                Thread.sleep(1500);

                eventQueue.publish(new CLIErrorEvent("ERROR: simulado" + message));
            } catch(InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                eventQueue.publish(new CLIProcessingEvent(false));
            }
        });
    }

    public void processMessage(String message) {
        processingExecutor.submit(() -> {
            eventQueue.publish(new CLIProcessingEvent(true));

            try {
                majoraDecision.decision(message, configurations.model());

            } catch(Exception e) {
                eventQueue.publish(new CLIErrorEvent(e.getMessage()));
            } finally {
                eventQueue.publish(new CLIProcessingEvent(false));
            }
        });
    }
}
