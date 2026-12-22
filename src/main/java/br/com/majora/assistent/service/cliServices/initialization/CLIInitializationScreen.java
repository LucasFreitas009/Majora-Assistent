package br.com.majora.assistent.service.cliServices.initialization;

import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CLIInitializationScreen {
    private final DependencyRegistry dependencyRegistry;

    public CLIInitializationScreen(DependencyRegistry dependencyRegistry) {
        this.dependencyRegistry = dependencyRegistry;
    }

    public List<AttributedString> renderInitialization(List<DependencyInfo> availableDependencies, boolean canContinue,int selectedIndex) {
        List<AttributedString> screen =  new ArrayList<>();

        screen.addAll(renderHeader());
        screen.addAll(renderComponentTitle());
        screen.addAll(renderDependencies());

        screen.add(new AttributedString(" "));
        screen.add(new AttributedString("────────────────────────────"));
        screen.add(new AttributedString(" "));
        screen.add(renderSystemStatus());

        screen.addAll(renderInstallationOptions(availableDependencies, canContinue, selectedIndex));

        return screen;
    }


    private List<AttributedString> renderDependencies() {
        List<DependencyInfo> dependencies = dependencyRegistry.getDependencies();

        AttributedStringBuilder names = new AttributedStringBuilder();
        AttributedStringBuilder statuses = new AttributedStringBuilder();

        for(DependencyInfo dependency : dependencies) {
            names.append(padRight(renderDependencyName(dependency), 18));
            statuses.append(padRight(renderDependencyStatus(dependency), 18));
        }

        return List.of(names.toAttributedString(), statuses.toAttributedString(), new AttributedString(" "));

    }

    private List<AttributedString> renderHeader() {
        AttributedStyle titleStyle = AttributedStyle.DEFAULT.foreground(AttributedStyle.CYAN).bold();

        return List.of(
                new AttributedString("MAJORA", titleStyle),
                new AttributedString(" "),
                new AttributedString("INICIALIZAÇÂO DO SISTEMA"),
                new AttributedString(" "),
                new AttributedString(" ")
        );
    }

    private List<AttributedString> renderComponentTitle() {
        return List.of(new AttributedString("───── COMPONENTES DO SISTEMA ─────"), new AttributedString(" "));
    }

    private AttributedString renderDependencyName(DependencyInfo dependency) {
        AttributedStyle style = dependency.getStatus() == DependencyStatus.INSTALLED
                ? AttributedStyle.DEFAULT.foreground(AttributedStyle.GREEN) : AttributedStyle.DEFAULT.foreground(AttributedStyle.RED);

        return new AttributedString("● " + dependency.getName(), style);
    }

    private AttributedString renderDependencyStatus(DependencyInfo dependency) {
        String status = switch (dependency.getStatus()) {
            case INSTALLED -> "INSTALLED";
            case NOT_INSTALLED -> "MISSING";
            case CHECKING -> "CHECKING";
            case INSTALLING -> "INSTALLING " + dependency.getProgress() + "%";
            case ERROR -> "ERROR";
            case STARTING -> "STARTING";
        };

        AttributedStyle style = switch (dependency.getStatus()) {
            case INSTALLED -> AttributedStyle.DEFAULT.foreground(AttributedStyle.GREEN);
            case NOT_INSTALLED, ERROR -> AttributedStyle.DEFAULT.foreground(AttributedStyle.RED);
            case CHECKING, INSTALLING, STARTING -> AttributedStyle.DEFAULT.foreground(AttributedStyle.YELLOW);
        };

        return new AttributedString("  " + status, style);
    }

    private AttributedString padRight(AttributedString content, int width) {
        AttributedStringBuilder builder = new AttributedStringBuilder();

        builder.append(content);

        int padding = Math.max(0, width - content.columnLength());

        builder.append(" ".repeat(padding));

        return builder.toAttributedString();
    }

    private AttributedString renderSystemStatus() {
        boolean ready = dependencyRegistry.getDependencies()
                .stream()
                .filter(DependencyInfo::isRequired)
                .allMatch(dependency ->
                        dependency.getStatus() == DependencyStatus.INSTALLED
                );

        String status = ready
                ? "SYSTEM STATUS: READY"
                : "SYSTEM STATUS: INCOMPLETE";

        AttributedStyle style = ready
                ? AttributedStyle.DEFAULT.foreground(AttributedStyle.GREEN).bold()
                : AttributedStyle.DEFAULT.foreground(AttributedStyle.RED).bold();

        return new AttributedString(status, style);
    }

    private List<AttributedString> renderInstallationOptions(List<DependencyInfo> availableDependencies, boolean canContinue, int selectedIndex) {
        List<AttributedString> options = new ArrayList<>();

        options.add(new AttributedString(" "));
        options.add(new AttributedString("────────────────────────────"));
        options.add(new AttributedString("OPÇÕES DE INSTALAÇÃO"));
        options.add(new AttributedString(" "));

        for (int i = 0; i < availableDependencies.size(); i++) {
            DependencyInfo dependency = availableDependencies.get(i);

            String indicator = i == selectedIndex ? "    > " : "      ";
            String option = indicator + "[" + (i + 1) + "] " + dependency.getName();

            options.add(padRight(new AttributedString(option), 28));
        }

        if (canContinue) {
            String indicator = selectedIndex == availableDependencies.size() ? "    > " : "      ";

            options.add(new AttributedString(indicator + "CONTINUAR"));
        }

        options.add(new AttributedString(" "));
        options.add(new AttributedString("↑ / ↓ Navegar     ENTER Selecionar     Q Sair"));

        return options;
    }
}
