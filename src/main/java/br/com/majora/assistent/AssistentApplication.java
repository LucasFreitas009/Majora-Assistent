package br.com.majora.assistent;

import br.com.majora.assistent.service.chat.ChatService;
import br.com.majora.assistent.service.cliServices.ProfileSelect;
import br.com.majora.assistent.service.cliServices.configurations.CLIConfiguration;
import br.com.majora.assistent.service.cliServices.display.CLIDisplay;
import br.com.majora.assistent.service.cliServices.header.CLIHeader;
import br.com.majora.assistent.service.cliServices.initialization.CLIInitialization;
import br.com.majora.assistent.service.cliServices.main.CLIMajora;
import br.com.majora.assistent.service.voice.VoiceService;
import br.com.majora.assistent.service.cliServices.MajoraCLI;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AssistentApplication implements CommandLineRunner {
	final VoiceService voiceService;
	final ChatService chatService;
	final CLIMajora majoraMain;
	final CLIInitialization initialization;
	final CLIConfiguration configurations;

	public AssistentApplication(VoiceService voiceService, ChatService chatService, CLIMajora majoraMain, CLIInitialization initialization, CLIConfiguration configurations) {
		this.voiceService = voiceService;
		this.chatService = chatService;
		this.majoraMain = majoraMain;
		this.initialization = initialization;
		this.configurations = configurations;
	}

	public static void main(String[] args) {
		SpringApplication.run(AssistentApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		if(!initialization.start()) {
			return;
		}

		if(configurations.interactionMode() == CLIConfiguration.InteractionMode.CHAT) {
			majoraMain.start();
		} else {

		}

		/*

		if(chatOrVoice) {
			chatService.startChat(model, cli::userLog, cli::isEmpty);
		} else {
			voiceService.startListening(model, cli::userLog, cli::isEmpty);
		}
		 */

	}
}
