package br.com.majora.assistent.service.cliServices.initialization;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DependencyInfo {
    private String name;
    private String description;
    private volatile DependencyStatus status;
    private volatile int progress;
    private boolean required;

    public void updateProgress(int progress) {
        this.progress = Math.max(0, Math.min(progress, 100));
    }
}
