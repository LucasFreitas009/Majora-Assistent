package br.com.majora.assistent.service.installation.ollama;

import br.com.majora.assistent.service.installation.OperatingSystem;
import org.springframework.stereotype.Service;

import java.util.function.IntConsumer;

@Service
public class OllamaWindowsInstaller implements OllamaPlatformInstaller {

    @Override
    public boolean supports(OperatingSystem operatingSystem) {
        return operatingSystem == OperatingSystem.WINDOWS;
    }

    @Override
    public void install(IntConsumer progressCallBack) throws Exception {
        Process process = new ProcessBuilder("powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command", "irm https://ollama.com/install.ps1 | iex")
                .inheritIO().start();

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
