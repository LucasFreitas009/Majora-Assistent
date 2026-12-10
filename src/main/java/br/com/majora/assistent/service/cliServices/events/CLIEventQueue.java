package br.com.majora.assistent.service.cliServices.events;

import org.springframework.stereotype.Service;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Service
public class CLIEventQueue {
    private final BlockingQueue<CLIEvent> events = new LinkedBlockingQueue<>();

    public void publish(CLIEvent event) {
        events.offer(event);
    }

    public CLIEvent consume() throws InterruptedException {
        return events.take();
    }

}
