package br.com.majora.assistent.service.installation.ollama;

import br.com.majora.assistent.service.installation.OperatingSystem;

import java.util.function.IntConsumer;

public interface OllamaPlatformInstaller {

    boolean supports(OperatingSystem operatingSystem);

    void install(IntConsumer progressCallBack) throws Exception;

    boolean requiresTerminalInteraction();
}
