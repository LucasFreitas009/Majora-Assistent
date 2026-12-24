package br.com.majora.assistent.service.tools.terminal;

import br.com.majora.assistent.model.error.CommandResultError;
import br.com.majora.assistent.model.request.commands.CommandResult;
import br.com.majora.assistent.model.response.instruction.ToolInstruction;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TerminalSystem {
    public CommandResult execute(ToolInstruction instruction, String userContent) {
        String command = instruction.getParameters().get("command").asString();
        List<String> arguments = new ArrayList<>();

        instruction.getParameters().get("arguments").forEach(argument -> arguments.add(argument.asString()));

        List<String> processCommand = new ArrayList<>();
        processCommand.add(command);
        processCommand.addAll(arguments);

        return executeCommand(processCommand, userContent);
    }

    private CommandResult executeCommand(List<String> processCommand, String userContent) {
        if(processCommand == null || processCommand.isEmpty()) {
            return CommandResultError.make("Lista de comandos vazia", "Não foi possível executar o comando solicitado, pois não existe nada.");
        }

        try {
            ProcessBuilder builder = new ProcessBuilder(processCommand);
            Process process = builder.start();

            CommandResult result = processData(processCommand, process);
            result.setOriginal_context(userContent);

            return result;

        } catch(IOException e) {
            return CommandResultError.make(e.getClass().getSimpleName(), e.getMessage());
        }
    }

    private CommandResult processData(List<String> processcommand, Process process) {
        try {
            CommandResult result = new CommandResult();

            List<Map<String, Object>> data = new ArrayList<>();

            result.setData(data);
            result.getData().add(new HashMap<>());

            result.getData().getFirst().put("executed_command", processcommand);

            Thread threadStdout = new Thread(() -> {
                result.getData().getFirst().put("stdout", read(process.getInputStream()));
            });

            Thread threadStderr = new Thread(() -> {
                result.getData().getFirst().put("stderr", read(process.getErrorStream()));
            });

            threadStdout.start();
            threadStderr.start();

            int status = process.waitFor();

            threadStdout.join();
            threadStderr.join();

            result.setSuccess(status == 0);

            return result;

        } catch(InterruptedException e) {
            return CommandResultError.make(e.getClass().getSimpleName(), e.getMessage());
        }
    }

    public String read(InputStream flow) {
        try(
                BufferedReader reader = new BufferedReader(new InputStreamReader(flow))
        ) {

            StringBuilder text = new StringBuilder();
            String line;

            while((line = reader.readLine()) != null) {
                text.append(line).append(System.lineSeparator());
            }

            return text.toString();
        } catch (IOException e) {
            return "Erro na leitura da saída de dados.";
        }
    }
}
