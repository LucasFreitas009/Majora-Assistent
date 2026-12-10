package br.com.majora.assistent.service.cliServices.header;

import lombok.Getter;
import lombok.Setter;
import org.jline.terminal.Terminal;
import org.jline.utils.AttributedString;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Getter
@Setter
public class CLIHeader {
    private final Terminal terminal;

    @Value("${majora.version}")
    private String version;

    @Value("${majora.model}")
    private String model;

    @Value("${majora.profile}")
    private String profile;

    private ComponentStatus voiceStatus = ComponentStatus.INACTIVE;
    private ComponentStatus browserStatus = ComponentStatus.INACTIVE;
    private ComponentStatus dataBaseStatus = ComponentStatus.INACTIVE;

    private final int HEADER_WIDTH = 60;

    public CLIHeader(Terminal terminal){//, String version, String model, String profile) {
        this.terminal = terminal;
        //this.version = version;
        //this.model = model;
        //this.profile = profile;
    }

    public List<AttributedString> renderHeader() {

        List<AttributedString> lines = new ArrayList<>();

        AttributedStringBuilder line = new AttributedStringBuilder();
        String indent = " ".repeat(calculateCenterOffset());

        //Linha nome sistema e versão
        String title = "  Majora";
        String v = "v" + this.version;

        line.append(indent);

        line.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.CYAN).bold());
        line.append(title);

        line.style(AttributedStyle.DEFAULT);
        line.append(" ".repeat(calcSpace(title, v)));

        line.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.WHITE));
        line.append(v);

        lines.add(line.toAttributedString());

        //Linha status do sistema
        line = new AttributedStringBuilder();

        line.append(indent);

        AttributedString indicator = createIndicator(ComponentStatus.ACTIVE);

        line.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.WHITE));
        line.append("  SISTEMA");

        line.style(AttributedStyle.DEFAULT);
        line.append(" ".repeat(calcSpace("  SISTEMA", indicator)));

        line.append(indicator);

        lines.add(line.toAttributedString());

        //Linha status navegador
        line = new AttributedStringBuilder();

        line.append(indent);

        line.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.WHITE));
        line.append("  NAVEGADOR");

        line.style(AttributedStyle.DEFAULT);
        line.append(" ".repeat(calcSpace("  NAVEGADOR", createIndicator(browserStatus))));


        line.append(createIndicator(browserStatus));

        lines.add(line.toAttributedString());

        //Linha status voice
        line = new AttributedStringBuilder();

        line.append(indent);

        line.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.WHITE));
        line.append("  VOICE");


        line.style(AttributedStyle.DEFAULT);
        line.append(" ".repeat(calcSpace("  VOICE", createIndicator(voiceStatus))));


        line.append(createIndicator(voiceStatus));

        lines.add(line.toAttributedString());

        //Linha status memory
        line = new AttributedStringBuilder();

        line.append(indent);

        line.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.WHITE));
        line.append("  MEMORY");


        line.style(AttributedStyle.DEFAULT);
        line.append(" ".repeat(calcSpace("  MEMORY", createIndicator(dataBaseStatus))));


        line.append(createIndicator(dataBaseStatus));

        lines.add(line.toAttributedString());

        return lines;
    }

    public int calcSpace(String right, String left) {
        return Math.max(1, HEADER_WIDTH - left.length() - right.length() - 4);
    }

    public int calcSpace(String right, AttributedString left) {
        return Math.max(1, HEADER_WIDTH - left.columnLength() - right.length() - 4);
    }

    private int calculateCenterOffset() {
        int terminalWidth = terminal.getWidth();

        return Math.max(0, (terminalWidth - HEADER_WIDTH) / 2);
    }

    private AttributedString createIndicator(ComponentStatus status) {
        AttributedStringBuilder builder = new AttributedStringBuilder();

        builder.style(AttributedStyle.DEFAULT.foreground(status.getColor()));

        builder.append("● ");

        builder.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.WHITE));
        builder.append(status.getStatus());

        return builder.toAttributedString();
    }
}
