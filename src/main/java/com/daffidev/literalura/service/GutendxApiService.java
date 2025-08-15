package com.daffidev.literalura.service;

import com.daffidev.literalura.dto.BookDTO;
import com.daffidev.literalura.dto.GutendxResponseDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

@Service
public class GutendxApiService {
    
    private static final String BASE_URL = "https://gutendx.com";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    public GutendxApiService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
    }
    
    public List<BookDTO> searchBooksByTitle(String title) {
        try {
            String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8);
            String url = BASE_URL + "/books?search=" + encodedTitle;
            
            GutendxResponseDTO response = makeRequest(url, GutendxResponseDTO.class);
            return response != null ? response.getResults() : List.of();
            
        } catch (Exception e) {
            System.err.println("Error buscando libros por título: " + e.getMessage());
            return List.of();
        }
    }
    
    public List<BookDTO> searchBooksByAuthor(String authorName) {
        try {
            String encodedAuthor = URLEncoder.encode(authorName, StandardCharsets.UTF_8);
            String url = BASE_URL + "/books?search=" + encodedAuthor;
            
            GutendxResponseDTO response = makeRequest(url, GutendxResponseDTO.class);
            return response != null ? response.getResults() : List.of();
            
        } catch (Exception e) {
            System.err.println("Error buscando libros por autor: " + e.getMessage());
            return List.of();
        }
    }
    
    public List<BookDTO> getBooksByLanguage(String language) {
        try {
            String url = BASE_URL + "/books?languages=" + language;
            
            GutendxResponseDTO response = makeRequest(url, GutendxResponseDTO.class);
            return response != null ? response.getResults() : List.of();
            
        } catch (Exception e) {
            System.err.println("Error obteniendo libros por idioma: " + e.getMessage());
            return List.of();
        }
    }
    
    public BookDTO getBookById(Long id) {
        try {
            String url = BASE_URL + "/books/" + id;
            return makeRequest(url, BookDTO.class);
            
        } catch (Exception e) {
            System.err.println("Error obteniendo libro por ID: " + e.getMessage());
            return null;
        }
    }
    
    private <T> T makeRequest(String url, Class<T> responseType) throws IOException, InterruptedException, JsonProcessingException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .GET()
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), responseType);
        } else {
            System.err.println("Error en la respuesta de la API: " + response.statusCode());
            return null;
        }
    }
}