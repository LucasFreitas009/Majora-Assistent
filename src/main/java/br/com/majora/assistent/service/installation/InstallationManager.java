package br.com.majora.assistent.service.installation;

import br.com.majora.assistent.service.cliServices.initialization.DependencyRegistry;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.IntConsumer;

@Service
public class InstallationManager {
    private final List<DependencyInstaller> installers;
    private final DependencyRegistry dependencyRegistry;

    public InstallationManager(List<DependencyInstaller> installers, DependencyRegistry dependencyRegistry) {
        this.installers = installers;
        this.dependencyRegistry = dependencyRegistry;
    }

    public void install(String dependencyName) throws Exception {
       getInstaller(dependencyName).install(progress -> dependencyRegistry.updateProgress(dependencyName, progress));
    }

    public boolean requiresTerminalInteraction(String dependencyName) {
        return getInstaller(dependencyName).requiresTerminalInteraction();
    }

    private DependencyInstaller getInstaller(String dependencyName) {
        return installers.stream()
                .filter(candidate -> candidate.supports(dependencyName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Nenhum instalador encontrado para: " + dependencyName));
    }
}
