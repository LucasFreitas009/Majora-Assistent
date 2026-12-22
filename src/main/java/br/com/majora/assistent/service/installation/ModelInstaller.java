package br.com.majora.assistent.service.installation;

import br.com.majora.assistent.service.ollama.OllamaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.function.IntConsumer;

@Service
public class ModelInstaller implements DependencyInstaller{
    private final OllamaService ollamaService;

    @Value("${ollama.model}")
    private String modelName;

    public ModelInstaller(OllamaService ollamaService) {
        this.ollamaService = ollamaService;
    }

    @Override
    public boolean supports(String dependencyName) {
        return dependencyName.equalsIgnoreCase("Modelo");
    }

    @Override
    public void install(IntConsumer progressCallback) throws Exception {
        ollamaService.pullModel(modelName, progressCallback);
    }
}
