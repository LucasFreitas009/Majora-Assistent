package br.com.majora.assistent.service.cliServices.initialization;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DependencyRegistry {
    private final List<DependencyInfo> dependencies = new ArrayList<>();

    public DependencyRegistry() {
        DependencyInfo ollama = new DependencyInfo();
        ollama.setName("Ollama");
        ollama.setDescription("Mecanismo de execução dos modelos de IA");
        ollama.setStatus(DependencyStatus.CHECKING);
        ollama.setRequired(true);

        DependencyInfo model = new DependencyInfo();
        model.setName("Modelo");
        model.setDescription("Modelo de inteligência artificial");
        model.setStatus(DependencyStatus.CHECKING);
        model.setRequired(true);

        DependencyInfo vosk = new DependencyInfo();
        vosk.setName("Vosk");
        vosk.setDescription("Mecanismo de reconhecimento de voz");
        vosk.setStatus(DependencyStatus.CHECKING);
        vosk.setRequired(false);

        dependencies.add(ollama);
        dependencies.add(model);
        dependencies.add(vosk);
    }

    public List<DependencyInfo> getDependencies() {
        return List.copyOf(dependencies);
    }

    public void updateStatus(String dependencyName, DependencyStatus status) {
        dependencies.stream()
                .filter(dependency -> dependency.getName().equalsIgnoreCase(dependencyName))
                .findFirst()
                .ifPresent(dependency -> dependency.setStatus(status));
    }

    public void updateProgress(String dependencyName, int progress) {
        dependencies.stream()
                .filter(dependency -> dependency.getName().equalsIgnoreCase(dependencyName))
                .findFirst()
                .ifPresent(dependency -> dependency.updateProgress(progress));
    }
}
