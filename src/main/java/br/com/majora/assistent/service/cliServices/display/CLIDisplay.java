package br.com.majora.assistent.service.cliServices.display;

import br.com.majora.assistent.service.cliServices.conversation.CLIConversation;
import br.com.majora.assistent.service.cliServices.events.CLIEventQueue;
import br.com.majora.assistent.service.cliServices.events.CLIExitEvent;
import br.com.majora.assistent.service.cliServices.events.CLIMessageEvent;
import br.com.majora.assistent.service.cliServices.header.CLIHeader;
import br.com.majora.assistent.service.cliServices.input.CLIINput;
import jakarta.annotation.PreDestroy;
import lombok.Getter;
import lombok.Setter;
import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStyle;
import org.jline.utils.Display;
import org.jline.utils.InfoCmp;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Getter
@Setter
public class CLIDisplay {
    private final Terminal terminal;
    private final Display display;
    private final CLIHeader header;
    private final CLIConversation conversation;
    private final CLIINput input;
    private final CLIEventQueue eventQueue;

    private int scrollOffSet = 0;
    private final KeyMap<String> keyMap = new KeyMap<>();
    private final BindingReader bindingReader;
    private static final String SCROLL_UP = "SCROLL_UP";
    private static final String SCROLL_DOWN = "SCROLL_DOWN";
    private static final String SCROLL_HOME = "SCROLL_HOME";
    private static final String SCROLL_END = "SCROLL_END";
    private static final String EXIT = "EXIT";
    private static final String ENTER = "ENTER";
    private static final String BACKSPACE = "BACKSPACE";

    private final Attributes originalAttributes;
    private boolean rawModeEnable = false;

    private boolean processing;
    private String errorMessage;

    private final ExecutorService displayExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService keyboardExecutor = Executors.newSingleThreadExecutor();
    private Terminal.SignalHandler previousResizeHandler;

    public CLIDisplay(Terminal terminal, CLIHeader header, CLIConversation conversation, CLIINput input, CLIEventQueue eventQueue) {
        this.terminal = terminal;
        this.header = header;
        this.conversation = conversation;
        this.input = input;
        this.eventQueue = eventQueue;

        this.display = new Display(terminal, true);
        this.display.resize(terminal.getHeight(), terminal.getWidth());
        this.bindingReader = new BindingReader(terminal.reader());

        this.originalAttributes = terminal.getAttributes();

        configureKeyBidings();
    }

    public void render() {
        displayExecutor.execute(this::renderDisplay);
    }

    private void renderDisplay() {
        List<AttributedString> screen = new ArrayList<>();

        List<AttributedString> headerLines = header.renderHeader();
        List<AttributedString> conversationLines = conversation.formatMessages(terminal.getWidth());

        screen.addAll(headerLines);

        int terminalHeight = terminal.getHeight();

        int headerHeight = headerLines.size();
        int inputHeight = 1;

        if(processing) {
            inputHeight++;
        }

        if(errorMessage != null) {
            inputHeight++;
        }

        int conversationHeight = Math.max(0, terminalHeight - headerHeight - inputHeight);

        List<AttributedString> visibleLines = getVisibleConversationLines(conversationLines, conversationHeight);

        screen.addAll(visibleLines);

        int emptyLines = conversationHeight - visibleLines.size();


        for(int i = 0; i < emptyLines; i++) {
            screen.add(new AttributedString(" "));
        }

        if(errorMessage != null) {
            screen.add(new AttributedString(" Error: " + errorMessage, AttributedStyle.DEFAULT.foreground(AttributedStyle.RED).bold()));
        }

        if(processing) {
            screen.add(new AttributedString((" Majora está processando...")));
        }

        screen.add(new AttributedString(" > " + input.getInput()));

        display.update(screen, -1);
    }

    private void registerResizeHandler() {
        previousResizeHandler = terminal.handle(Terminal.Signal.WINCH, signal -> {
           displayExecutor.execute(() -> {

               display.clear();

               display.resize(
                       terminal.getHeight(),
                       terminal.getWidth()
               );


               renderDisplay();
           });
        });
    }

    private List<AttributedString> getVisibleConversationLines(List<AttributedString> conversationLines, int conversationHeight) {
        int maxScrollOffSet = Math.max(0, conversationLines.size() - conversationHeight);

        scrollOffSet = Math.max(0, Math.min(scrollOffSet, maxScrollOffSet));

        int endIndex = conversationLines.size() - scrollOffSet;

        int startIndex = Math.max(0, endIndex - conversationHeight);

        return conversationLines.subList(startIndex, endIndex);
    }

    private void configureKeyBidings() {
        keyMap.bind(SCROLL_UP, KeyMap.key(terminal, InfoCmp.Capability.key_ppage));
        keyMap.bind(SCROLL_DOWN, KeyMap.key(terminal, InfoCmp.Capability.key_npage));
        keyMap.bind(SCROLL_HOME, KeyMap.key(terminal, InfoCmp.Capability.key_home));
        keyMap.bind(SCROLL_END, KeyMap.key(terminal, InfoCmp.Capability.key_end));
        keyMap.bind(ENTER, "\r");
        keyMap.bind(BACKSPACE, "\u007f");
        keyMap.bind(BACKSPACE, "\b");
        keyMap.bind(EXIT, "\u0003");

        keyMap.setNomatch("OTHER");
        keyMap.setUnicode("OTHER");
    }

    private void readKeyBoardInput() {
        keyboardExecutor.execute(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    String action = bindingReader.readBinding(keyMap);

                    if(action == null || action.equals("EXIT")) {
                        eventQueue.publish(new CLIExitEvent());
                        break;
                    }

                    handleKeyAction(action);
                }
            } catch (Exception e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    public void startKeyboardInput() {
        readKeyBoardInput();
    }

    private void handleKeyAction(String action) {
        switch (action) {
            case SCROLL_UP -> scrollOffSet += 3;

            case SCROLL_DOWN -> scrollOffSet -= 3;

            case SCROLL_HOME -> scrollOffSet = Integer.MAX_VALUE;

            case SCROLL_END -> scrollOffSet = 0;

            case ENTER -> {
                String message = input.consumeInput();

                if(!message.isBlank()) {
                    eventQueue.publish(new CLIMessageEvent(message));
                }
            }

            case BACKSPACE -> {
                input.deleteLastCharacter();
                render();
            }

            case "OTHER" -> {
                String character = bindingReader.getLastBinding();

                if(character != null && !character.isEmpty()) {
                    boolean isControlCharacter = character.codePoints().anyMatch(Character::isISOControl);

                    if(!isControlCharacter) {
                        input.append(character);
                    }
                }
            }

            default -> {
                return;
            }
        }

        render();
    }

    private void restoreTerminal() {
        if(rawModeEnable) {
            terminal.setAttributes(originalAttributes);
            terminal.puts(InfoCmp.Capability.keypad_local);
            terminal.flush();

            rawModeEnable = false;
        }
    }

    public void initializeTerminal() {
        terminal.enterRawMode();
        rawModeEnable = true;

        terminal.puts(InfoCmp.Capability.keypad_xmit);
        terminal.flush();

        registerResizeHandler();

        display.resize(terminal.getHeight(), terminal.getWidth());
    }

    @PreDestroy
    public void shutdown() {
        keyboardExecutor.shutdownNow();
        displayExecutor.shutdown();


        if(previousResizeHandler != null) {
            terminal.handle(
                    Terminal.Signal.WINCH,
                    previousResizeHandler
            );
        }

        restoreTerminal();
    }

}
