package br.com.majora.assistent.service.cliServices.initialization;

import jakarta.annotation.PreDestroy;
import org.jline.terminal.Terminal;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
import org.jline.utils.Display;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Service
public class CLIInitializationDisplay {
    private final Terminal terminal;
    private final Display display;
    private final CLIInitializationScreen initializationScreen;

    private volatile List<DependencyInfo> availableDependencies = List.of();
    private volatile boolean canContinue;

    private Terminal.SignalHandler previousResizeHandler;
    private final ExecutorService displayExecutor = Executors.newSingleThreadExecutor();

    private volatile int selectedIndex;
    private volatile boolean suspended = false;

    public CLIInitializationDisplay(Terminal terminal, CLIInitializationScreen initializationScreen) {
        this.terminal = terminal;
        this.initializationScreen = initializationScreen;

        this.display = new Display(terminal, true);
        this.display.resize(terminal.getHeight(), terminal.getWidth());

        registerResizeHandler();
    }

    public void render(List<DependencyInfo> availableDependencies, boolean canContinue, int selectedIndex) {
        this.availableDependencies = List.copyOf(availableDependencies);
        this.canContinue = canContinue;
        this.selectedIndex = selectedIndex;

        displayExecutor.submit(this::renderDisplay);
    }

    private void registerResizeHandler() {
        if(suspended) {
            return;
        }

        previousResizeHandler = terminal.handle(Terminal.Signal.WINCH, signal -> {

           displayExecutor.submit(() -> {
              display.clear();

              display.resize(terminal.getHeight(), terminal.getWidth());

              renderDisplay();
           });
        });
    }

    private void renderDisplay() {
        if(suspended) {
            return;
        }

        List<AttributedString> screen = initializationScreen.renderInitialization(availableDependencies, canContinue, selectedIndex);

        List<AttributedString> centeredScreen = screen.stream().map(this::center).toList();

        display.update(centeredScreen, -1);
    }

    private AttributedString center(AttributedString content) {
        int terminalWidth = terminal.getWidth();
        int contentWidth = content.columnLength();

        int padding = Math.max(0, (terminalWidth - contentWidth) / 2);

        AttributedStringBuilder builder = new AttributedStringBuilder();

        builder.append(" ".repeat(padding));
        builder.append(content);

        return builder.toAttributedString();
    }

    public void suspend() throws Exception {
        suspended = true;

        displayExecutor.submit(() -> display.clear()).get();
    }

    public void resume() {
        displayExecutor.submit(() -> {
            suspended = false;
            renderDisplay();
        });
    }

    @PreDestroy
    public void shutdown() {
        displayExecutor.shutdown();

        try {
            if (!displayExecutor.awaitTermination(2, TimeUnit.SECONDS)) {
                displayExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            displayExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        if (previousResizeHandler != null) {
            terminal.handle(Terminal.Signal.WINCH, previousResizeHandler);
        }

        display.clear();
    }
}
