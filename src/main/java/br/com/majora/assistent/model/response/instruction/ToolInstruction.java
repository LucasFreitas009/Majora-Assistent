package br.com.majora.assistent.model.response.instruction;

import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.JsonNode;

@Getter
@Setter
public class ToolInstruction {
    private String tool;
    private String action;
    private JsonNode parameters;
    private String context;
}
