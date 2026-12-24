package br.com.majora.assistent.service.majoraClient;

import br.com.majora.assistent.model.request.commands.CommandInstruction;
import br.com.majora.assistent.model.request.commands.CommandResult;
import br.com.majora.assistent.service.CommandService;
import br.com.majora.assistent.service.cliServices.animations.MajoraCommandEmptyLog;
import br.com.majora.assistent.service.cliServices.animations.MajoraUserLog;
import br.com.majora.assistent.service.cliServices.events.CLIEventQueue;
import br.com.majora.assistent.service.cliServices.events.CLIResponseEvent;
import br.com.majora.assistent.service.db.DatabaseExecuteQuery;
import br.com.majora.assistent.service.executor.ExecutorService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Profile("basic")
public class DecisionLoopBasic implements DecisionLoop{
    private final ExecutorService executor;
    private final CLIEventQueue eventQueue;

    public DecisionLoopBasic(ExecutorService executor, CLIEventQueue eventQueue) {
        this.executor = executor;
        this.eventQueue = eventQueue;
    }

    @Override
    public void decisionLoop(CommandInstruction instruction, String content, String modelLLM, CommandService commandService, MajoraService majoraService, ObjectMapper mapper) {
        if(instruction.getAction().equalsIgnoreCase("noAction")) {
            eventQueue.publish(new CLIResponseEvent(instruction.getContext()));

            return;
        }

        //System.out.println(instruction.getAction());

        while(!instruction.getAction().equalsIgnoreCase("noAction")) {
            //System.out.println(instruction.getAction());
            instruction = executor.verifyActionBasic(instruction.getAction(), content, modelLLM, instruction, commandService, majoraService, mapper);

            eventQueue.publish(new CLIResponseEvent(instruction.getContext()));
        }
    }
}
