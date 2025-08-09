package com.alurachallenge.literalura.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ConvierteDatos implements IConvierteDatos {
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public <T> T obtenerDatos(String json, Class<T> clase) {
        try {
            // Lee el string JSON y lo mapea a la clase proporcionada.
            return objectMapper.readValue(json, clase);
        } catch (JsonProcessingException e) {
            // Maneja errores si el JSON está mal formado o no coincide con la clase.
            throw new RuntimeException(e);
        }
    }
}