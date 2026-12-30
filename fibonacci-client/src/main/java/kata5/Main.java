package kata5;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class Main {
    private static final String ADDRESS = "http://localhost:8080";
    private static final List<String> ROUTES = List.of("/api/v1/fibonacci/", "/api/v2/fibonacci/");

    static void main() throws InterruptedException {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()) {
            while (true) {
                for (String route : ROUTES) call(client, route);
                Thread.sleep(1000);
            }
        }
    }

    private static void call(HttpClient client, String route) throws InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(ADDRESS + route + "?n=10"))
                .timeout(Duration.ofSeconds(5))
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String node = response.headers().firstValue("X-Node").orElse("unknown");
            System.out.println(route + " | " + response.statusCode() + " | " + node
                    + (response.statusCode() == 200 ? " | " + response.body() : ""));
        } catch (IOException e) {
            System.out.println(route + " | " + e.getMessage());
        }
    }
}