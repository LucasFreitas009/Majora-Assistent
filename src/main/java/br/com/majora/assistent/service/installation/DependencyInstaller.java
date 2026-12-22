package br.com.majora.assistent.service.installation;

import java.util.function.IntConsumer;

public interface DependencyInstaller {

    boolean supports(String dependencyName);

    void install(IntConsumer progressCallBack) throws Exception;

    default boolean requiresTerminalInteraction() {
        return false;
    }
}
