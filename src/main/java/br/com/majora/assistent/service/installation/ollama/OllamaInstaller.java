package br.com.majora.assistent.service.installation.ollama;

import br.com.majora.assistent.service.installation.DependencyInstaller;
import br.com.majora.assistent.service.installation.OperatingSystem;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.IntConsumer;

@Service
public class OllamaInstaller implements DependencyInstaller {
    private final OperatingSystemService operatingSystemService;
    private final List<OllamaPlatformInstaller> platformInstallers;

    public OllamaInstaller(OperatingSystemService operatingSystemService, List<OllamaPlatformInstaller> platformInstallers) {
        this.operatingSystemService = operatingSystemService;
        this.platformInstallers = platformInstallers;
    }

    @Override
    public boolean supports(String dependencyName) {
        return getPlatformaInstaller().requiresTerminalInteraction();
    }

    @Override
    public void install(IntConsumer progressCallBack) throws Exception {
        getPlatformaInstaller().install(progressCallBack);
    }

    private OllamaPlatformInstaller getPlatformaInstaller() {
        OperatingSystem operatingSystem = operatingSystemService.getOperationSystem();

        return platformInstallers.stream()
                .filter(candidate -> candidate.supports(operatingSystem))
                .findFirst()
                .orElseThrow(() -> new UnsupportedOperationException("Sistema operacional não suportado: " + operatingSystem));
    }

}
