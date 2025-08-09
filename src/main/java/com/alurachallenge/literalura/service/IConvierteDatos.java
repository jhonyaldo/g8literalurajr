package com.alurachallenge.literalura.service;

public interface IConvierteDatos {
    // Método genérico para convertir un JSON a cualquier tipo de clase.
    <T> T obtenerDatos(String json, Class<T> clase);
}