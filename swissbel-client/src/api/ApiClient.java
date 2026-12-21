package api;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {
    protected static final String DEFAULT_BASE_URL = "http://localhost:8080/api";
    protected final String baseUrl;
    protected final HttpClient http;
    protected final Gson gson = new Gson();
    private String authToken;

    public ApiClient() {
        this(DEFAULT_BASE_URL);
    }

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    }

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public String getAuthToken() {
        return authToken;
    }

    protected HttpRequest.Builder requestBuilder(String path) {
        HttpRequest.Builder b = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + path))
            .timeout(Duration.ofSeconds(10));
        if (authToken != null && !authToken.isBlank()) {
            b.header("Authorization", "Bearer " + authToken);
        }
        return b;
    }

    protected String sendAndRequireOk(HttpRequest request, String action) throws IOException, InterruptedException {
        HttpResponse<String> res = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 200 && res.statusCode() < 300) {
            return res.body();
        }
        throw new IOException(action + " gagal (HTTP " + res.statusCode() + "): " + res.body());
    }
}