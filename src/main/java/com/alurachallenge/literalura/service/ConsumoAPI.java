package com.alurachallenge.literalura.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ConsumoAPI {
    public String obtenerDatos(String url) {
        // Crea un cliente HTTP con configuración por defecto.
        HttpClient client = HttpClient.newHttpClient();

        // Construye una solicitud GET para la URL proporcionada.
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        HttpResponse<String> response = null;
        try {
            // Envía la solicitud y espera la respuesta.
            // BodyHandlers.ofString() indica que queremos el cuerpo de la respuesta como un String.
            response = client
                    .send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            // Maneja errores de red (ej: no hay internet).
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            // Maneja errores si la conexión es interrumpida.
            throw new RuntimeException(e);
        }

        // Obtiene el cuerpo de la respuesta (el JSON) y lo devuelve.
        String json = response.body();
        return json;
    }
}