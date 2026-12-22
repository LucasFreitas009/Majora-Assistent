package br.com.majora.assistent.service.installation.ollama;

import br.com.majora.assistent.service.installation.OperatingSystem;
import org.springframework.stereotype.Service;

import java.util.function.IntConsumer;

@Service
public class OllamaLinuxInstaller implements OllamaPlatformInstaller {

    @Override
    public boolean supports(OperatingSystem operatingSystem) {
        return operatingSystem == OperatingSystem.LINUX;
    }

    @Override
    public void install(IntConsumer progressCallBack) throws Exception {
        String command = "curl -fsSL https://ollama.com/install.sh | sh";

        Process process = new ProcessBuilder("sh", "-c", command).inheritIO().start();

        int exitCode = process.waitFor();

        if(exitCode != 0) {
            throw new RuntimeException("Falha durante a instalação do Ollama. Código: " + exitCode);
        }
    }

    @Override
    public boolean requiresTerminalInteraction() {
        return true;
    }
}
