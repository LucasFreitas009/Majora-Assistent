package br.com.majora.assistent.model.error;

import br.com.majora.assistent.model.request.commands.CommandResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommandResultError {

    public static CommandResult make(String type, String message) {
        Map<String, Object> info = new HashMap<>();

        info.put("type", type);
        info.put("message", message);

        CommandResult result = new CommandResult();
        result.setSuccess(false);
        result.setData(List.of(info));

        return result;
    }
}
