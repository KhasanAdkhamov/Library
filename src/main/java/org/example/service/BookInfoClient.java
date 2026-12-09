package org.example.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

public class BookInfoClient {
    private final HttpClient httpClient;
    private final String baseUrl;

    public BookInfoClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newHttpClient();
    }

    public Optional<String> find(int id) throws IOException, InterruptedException {
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/books/" + id))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        int statusCode = httpResponse.statusCode();
        if (statusCode == 404) {
            return Optional.empty();
        } else if (statusCode != 200) {
            throw new IOException("ошибка сервера " + statusCode);
        }
        return Optional.of(httpResponse.body());
    }



}
