package com.jcorp.jlauncher;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AccountClient {
    private static final String BASE = "http://localhost:8080/api";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public Map<String, String> register(
            String username, String email, String password) throws Exception {

        return post("/accounts/register",
                "{\"username\":\"" + escape(username) +
                "\",\"email\":\"" + escape(email) +
                "\",\"password\":\"" + escape(password) + "\"}", null);
    }

    public Map<String, String> login(
            String login, String password) throws Exception {

        return post("/accounts/login",
                "{\"login\":\"" + escape(login) +
                "\",\"password\":\"" + escape(password) + "\"}", null);
    }

    public Map<String, String> me(String token) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/accounts/me"))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        return send(request);
    }

    public Map<String, String> logout(String token) throws Exception {
        return post("/accounts/logout", "{}", token);
    }

    private Map<String, String> post(
            String path, String json, String token) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE + path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));

        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        return send(builder.build());
    }

    private Map<String, String> send(HttpRequest request) throws Exception {
        HttpResponse<String> response =
                http.send(request, HttpResponse.BodyHandlers.ofString());

        Map<String, String> result = parse(response.body());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String error = result.getOrDefault(
                    "error", "Помилка сервера: HTTP " + response.statusCode());
            throw new Exception(error);
        }

        return result;
    }

    private Map<String, String> parse(String json) {
        Map<String, String> result = new HashMap<>();

        String[] keys = {
                "success", "message", "token",
                "error", "id", "username", "email"
        };

        for (String key : keys) {
            Pattern pattern = Pattern.compile(
                    "\"" + Pattern.quote(key) +
                    "\"\\s*:\\s*(?:\"((?:\\\\.|[^\"\\\\])*)\"|(true|false|null|-?\\d+))");

            Matcher matcher = pattern.matcher(json);

            if (matcher.find()) {
                String value = matcher.group(1) != null
                        ? unescape(matcher.group(1))
                        : matcher.group(2);

                result.put(key, value);
            }
        }

        return result;
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String unescape(String value) {
        return value.replace("\\\"", "\"")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\\", "\\");
    }
}