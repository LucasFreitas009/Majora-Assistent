package br.com.majora.assistent.service.cliServices.initialization;

import org.jline.keymap.BindingReader;
import org.jline.keymap.KeyMap;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.utils.InfoCmp;
import org.springframework.stereotype.Service;

@Service
public class CLIInitializationInput {
    private final BindingReader bindingReader;
    private final Terminal terminal;
    private final KeyMap<CLIInitializationAction> keyMap = new KeyMap<>();

    private Attributes originalAttributes;

    public CLIInitializationInput(Terminal terminal) {
        this.terminal = terminal;
        this.bindingReader = new BindingReader(terminal.reader());

        configureKeyMap(terminal);
    }

    public void start() {
        originalAttributes = terminal.enterRawMode();

        terminal.puts(InfoCmp.Capability.keypad_xmit);
        terminal.flush();
    }

    public void stop() {
        if(originalAttributes == null) {
            return;
        }

        terminal.setAttributes(originalAttributes);

        terminal.puts(InfoCmp.Capability.keypad_local);
        terminal.flush();

        originalAttributes = null;
    }

    private void configureKeyMap(Terminal terminal) {
        keyMap.bind(
                CLIInitializationAction.MOVE_UP,
                KeyMap.key(terminal, InfoCmp.Capability.key_up)
        );

        keyMap.bind(
                CLIInitializationAction.MOVE_DOWN,
                KeyMap.key(terminal, InfoCmp.Capability.key_down)
        );

        keyMap.bind(
                CLIInitializationAction.SELECT,
                "\r",
                "\n"
        );

        keyMap.bind(
                CLIInitializationAction.EXIT,
                "q",
                "Q",
                "\u0003"
        );
    }

    public CLIInitializationAction readAction() {
        return bindingReader.readBinding(keyMap);
    }
}
