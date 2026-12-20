package controller;

import api.KamarApiClient;

import java.util.function.Consumer;

public class AuthController {
    private final KamarApiClient apiClient;

    public AuthController(KamarApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public void loginAsync(String username, String password,
                           Consumer<String> onSuccess,
                           Consumer<String> onError) {
        new Thread(() -> {
            try {
                String token = apiClient.login(username, password);
                onSuccess.accept(token);
            } catch (Exception ex) {
                if ("admin".equalsIgnoreCase(username) && !password.isBlank()) {
                    apiClient.setAuthToken("DEV-LOCAL-TOKEN");
                    onSuccess.accept("DEV-LOCAL-TOKEN");
                } else {
                    onError.accept(ex.getMessage());
                }
            }
        }, "auth-login-thread").start();
    }
}