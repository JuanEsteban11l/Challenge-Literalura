package com.challenge.literalura;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class GutendexService {

    // {titulo} lo rellena RestTemplate, que también codifica espacios y símbolos como &.
    private static final String API_URL = "https://gutendex.com/books/?search={titulo}";

    private final RestTemplate restTemplate;

    public GutendexService() {
        SimpleClientHttpRequestFactory conexion = new SimpleClientHttpRequestFactory();
        conexion.setConnectTimeout(10_000);
        conexion.setReadTimeout(60_000); // Gutendex puede tardar bastante en búsquedas nuevas
        this.restTemplate = new RestTemplate(conexion);
    }

    // Devuelve el primer resultado, o vacío si no hay ninguno.
    public Optional<GutendexBook> buscarLibroPorTitulo(String titulo) {
        GutendexResponse respuesta = restTemplate.getForObject(API_URL, GutendexResponse.class, titulo);
        if (respuesta == null || respuesta.getResults() == null) {
            return Optional.empty();
        }
        return respuesta.getResults().stream().findFirst();
    }
}
