package br.com.majora.assistent;

import br.com.majora.assistent.service.chat.ChatService;
import br.com.majora.assistent.service.cliServices.ProfileSelect;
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
	final MajoraCLI cli;
	final CLIMajora majoraMain;
	final CLIInitialization initial;

	public AssistentApplication(VoiceService voiceService, ChatService chatService, MajoraCLI cli, CLIHeader header, CLIDisplay display, CLIMajora majoraMain, CLIInitialization initial) {
		this.voiceService = voiceService;
		this.chatService = chatService;
		this.cli = cli;
		this.majoraMain = majoraMain;
		this.initial = initial;
	}

	public static void main(String[] args) {
		ProfileSelect start = new ProfileSelect();
		String profile = start.selectProfile();

		SpringApplication application = new SpringApplication(AssistentApplication.class);
		application.setAdditionalProfiles(profile);

		application.run(args);
	}

	@Override
	public void run(String... args) throws Exception {
		//System.out.println(decision.decisionLoop("Crie dois arquivos para mim na pasta /home/lucas/projetos com os nomes teste1.txt e teste2.txt", "majora:latest"));

		//String model = cli.menu();
		//boolean chatOrVoice = cli.chatOrVoice();

		initial.start();

		//majoraMain.start();

		/*

		if(chatOrVoice) {
			chatService.startChat(model, cli::userLog, cli::isEmpty);
		} else {
			voiceService.startListening(model, cli::userLog, cli::isEmpty);
		}
		 */

	}
}
