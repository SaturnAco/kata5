package kata5;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public final class Webservice {
    private final String id;
    private final String host;
    private final int port;
    private final String consul;
    private final String service;

    public Webservice(String id, String host, int port, String consul, String service) {
        this.id = id;
        this.host = host;
        this.port = port;
        this.consul = consul;
        this.service = service;
    }

    public void start() throws IOException, InterruptedException {
        Javalin app = Javalin.create(this::init).start(host, port);
        try {
            register();
            System.out.println("Registered: " + id + " in " + service);
        } catch (IOException | InterruptedException | RuntimeException failure) {
            app.stop();
            throw failure;
        }
    }

    private void init(JavalinConfig config) {
        config.routes.get("/", this::fibonacci);
        config.routes.get("/health", context -> context.result("OK"));
    }

    private void fibonacci(Context context) {
        context.header("X-Node", id);
        String value = context.queryParam("n");
        int terms = value != null && value.matches("\\d{1,2}") ? Integer.parseInt(value) : 0;
        if (terms < 1 || terms > 47) {
            context.status(400).result("n must be between 1 and 47");
            return;
        }
        context.contentType("application/json").result(new Gson().toJson(fibonacci(terms)));
    }

    private int[] fibonacci(int n) {
        int[] result = new int[n];
        int a = 0;
        int b = 1;
        for (int i = 0; i < n; i++) {
            result[i] = a;
            a = b;
            b += result[i];
        }
        return result;
    }

    private void register() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest
                .newBuilder(URI.create(consul).resolve("/v1/agent/service/register"))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json()))
                .build();
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()) {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                throw new IOException("Consul rejected the registration: " + response.body());
            }
        }
    }

    private String address() {
        boolean local = "localhost".equals(host) || "127.0.0.1".equals(host) || "0.0.0.0".equals(host);
        return local ? "host.docker.internal" : host;
    }

    private String json() {
        return new Gson().toJson(Map.of(
                "ID", id,
                "Name", service,
                "Address", address(),
                "Port", port,
                "Check", Map.of(
                        "HTTP", "http://" + address() + ":" + port + "/health",
                        "Interval", "5s",
                        "Timeout", "2s",
                        "DeregisterCriticalServiceAfter", "10m")));
    }
}