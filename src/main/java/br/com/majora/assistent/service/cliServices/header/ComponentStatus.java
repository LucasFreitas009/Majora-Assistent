package br.com.majora.assistent.service.cliServices.header;

import lombok.Getter;
import org.jline.utils.AttributedStyle;

@Getter
public enum ComponentStatus {
    ACTIVE(AttributedStyle.GREEN, "ATIVO"),
    INACTIVE(AttributedStyle.RED, "INATIVO"),
    STANDBY(AttributedStyle.YELLOW, "STANDBY"),
    BUSY(AttributedStyle.CYAN, "OCUPADO"),
    INITIALIZING(AttributedStyle.YELLOW, "INCIANDO");

    private final int color;
    private final String status;

    ComponentStatus(int color, String status) {
        this.color = color;
        this.status = status;
    }


}
