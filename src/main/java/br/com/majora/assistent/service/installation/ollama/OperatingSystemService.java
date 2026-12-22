package br.com.majora.assistent.service.installation.ollama;

import br.com.majora.assistent.service.installation.OperatingSystem;
import org.springframework.stereotype.Service;

@Service
public class OperatingSystemService {
    public OperatingSystem getOperationSystem() {
        String os = System.getProperty("os.name").toLowerCase();

        if(os.startsWith("windows")) {
            return OperatingSystem.WINDOWS;
        }

        if(os.contains("linux")) {
            return OperatingSystem.LINUX;
        }

        return OperatingSystem.UNKNOWN;
    }

}
