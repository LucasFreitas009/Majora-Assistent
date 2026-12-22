package br.com.majora.assistent.service.dependency;

import br.com.majora.assistent.service.cliServices.initialization.DependencyRegistry;
import br.com.majora.assistent.service.cliServices.initialization.DependencyStatus;
import br.com.majora.assistent.service.ollama.OllamaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

@Service
public class DependencyChecker {
    private final DependencyRegistry dependencyRegistry;
    private final OllamaService ollamaService;

    @Value("${ollama.model}")
    private String modelName;

    @Value("${vosk-path}")
    private String voskModelPath;

    public DependencyChecker(DependencyRegistry dependencyRegistry, OllamaService ollamaService) {
        this.dependencyRegistry = dependencyRegistry;
        this.ollamaService = ollamaService;
    }

    private void checkOllama() {
        try {
            Process process = new ProcessBuilder("ollama", "--version")
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();

            if(process.waitFor(3, TimeUnit.SECONDS) && process.exitValue() == 0) {
                if(!ollamaService.isAvailable()) {
                    dependencyRegistry.updateStatus("Ollama", DependencyStatus.STARTING);

                    ollamaService.startServer();

                    for (int i = 0; i < 10; i++) {
                        if(ollamaService.isAvailable()) {
                            dependencyRegistry.updateStatus("Ollama", DependencyStatus.INSTALLED);
                            return;
                        }

                        Thread.sleep(500);
                    }

                } else {
                    dependencyRegistry.updateStatus("Ollama", DependencyStatus.INSTALLED);
                    return;
                }

                dependencyRegistry.updateStatus("Ollama", DependencyStatus.ERROR);

            } else {
                dependencyRegistry.updateStatus("Ollama", DependencyStatus.NOT_INSTALLED);
            }
        } catch (IOException e) {
            dependencyRegistry.updateStatus("Ollama", DependencyStatus.NOT_INSTALLED);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            dependencyRegistry.updateStatus("Ollama", DependencyStatus.ERROR);
        }
    }

    private void checkQwen() {
        try {
            if (!ollamaService.isAvailable()) {
                dependencyRegistry.updateStatus("Modelo", DependencyStatus.ERROR);
                return;
            }

            boolean installed = ollamaService.hasModel(modelName);

            dependencyRegistry.updateStatus(
                    "Modelo",
                    installed ? DependencyStatus.INSTALLED : DependencyStatus.NOT_INSTALLED
            );

        } catch (IOException e) {
            dependencyRegistry.updateStatus("Modelo", DependencyStatus.ERROR);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            dependencyRegistry.updateStatus("Modelo", DependencyStatus.ERROR);
        }
    }

    private void checkVosk() {
        Path modelPath = Paths.get(voskModelPath);

        if (Files.isDirectory(modelPath) && Files.isReadable(modelPath)) {
            dependencyRegistry.updateStatus("Vosk", DependencyStatus.INSTALLED);
        } else {
            dependencyRegistry.updateStatus("Vosk", DependencyStatus.NOT_INSTALLED);
        }
    }

    public void checkDependencies() {
        checkOllama();
        checkQwen();
        checkVosk();
    }

}
