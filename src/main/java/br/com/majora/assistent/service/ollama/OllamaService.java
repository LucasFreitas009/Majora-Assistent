package br.com.majora.assistent.service.ollama;

import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.stream.Stream;

@Service
public class OllamaService {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper;

    public OllamaService(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public boolean isAvailable() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:11434/api/tags"))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();

            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());

            return response.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    public void startServer() throws IOException {
        new ProcessBuilder("ollama", "serve")
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
    }

    public boolean hasModel(String modelName) throws IOException, InterruptedException {
        String body = "{\"model\":\"" + modelName + "\"}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:11434/api/show"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .timeout(Duration.ofSeconds(5))
                .build();

        HttpResponse<Void> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.discarding()
        );

        return response.statusCode() == 200;
    }

    public void pullModel(String modelName, IntConsumer progressCallBack) throws IOException, InterruptedException {
        String body = mapper.writeValueAsString(Map.of("model", modelName, "stream", true));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:11434/api/pull"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<Stream<String>> response = httpClient.send(request, HttpResponse.BodyHandlers.ofLines());

        if(response.statusCode() != 200) {
            response.body().close();

            throw new IOException("Falha ao solicitar download do modelo. Código http: " + response.statusCode());
        }

        Map<String, LayerProgress> layers = new HashMap<>();
        boolean succes = false;

        try(Stream<String> lines = response.body()) {
            Iterator<String> iterator = lines.iterator();

            while(iterator.hasNext()) {
                String line = iterator.next();

                JsonNode event = mapper.readTree(line);

                String status = event.path("status").asString("");

                if(event.has("error")) {
                    throw new IOException("Erro no download: " + event.path("error").asString());
                }

                if(status.equals("succes")) {
                    succes = true;
                    break;
                }

                if(event.has("digest") && event.has("total") && event.has("completed")) {
                    String digest = event.path("digest").asString();

                    long total = event.path("total").asLong();
                    long completed = event.path("completed").asLong();

                    if(total > 0) {
                        layers.put(digest, new LayerProgress(total, completed));

                        long totalSize = layers.values().stream().mapToLong(layer -> layer.total).sum();

                        long completedSize = layers.values().stream().mapToLong(layer -> layer.completed).sum();

                        int progress = (int) ((double) completedSize / totalSize * 100);

                        progressCallBack.accept(Math.min(progress, 99));
                    }
                }
            }
        }
    }


    public static class LayerProgress {
        private long total;
        private long completed;

        public LayerProgress(long total, long completed) {
            this.total = total;
            this.completed = completed;
        }
    }
}
