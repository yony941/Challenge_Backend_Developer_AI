
package com.hackerrank.sample;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*; // usar JUnit Assertions
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


/**
 * Prueba dinámica basada en JSON lines para validar la API de comparación.
 * Cubre: solicitud inválida (400), comparación válida (200) y recurso inexistente (404).
 */
@SpringBootTest
@AutoConfigureMockMvc
class HttpJsonDynamicUnitCompareTest {
    

    /** Declaración para utilizar L4J */
    private static final Logger log = LoggerFactory.getLogger(HttpJsonDynamicUnitCompareTest.class);

    // ANSI (opcional, solo para lectura clara  en consola local)
    private static final String GREEN = "\u001B[32m";
    private static final String RED   = "\u001B[31m";
    private static final String CYAN  = "\u001B[36m";
    private static final String RESET = "\u001B[0m";


    /** Cliente de pruebas para el stack MVC de Spring (sin iniciar servidor real). */
    @Autowired
    private MockMvc mockMvc;

    /** Mapper Jackson para parsear y comparar estructuras JSON. */
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRunAllCompareCasesFromJsonLines() throws Exception {
        // Carga del archivo de casos desde el classpath y lectura línea por línea (JSON lines)
        InputStream inputStream = getClass().getResourceAsStream("/testcasesCompare/http02.json");
        if (inputStream == null) {
            throw new IllegalStateException("No se encontró el recurso /testcasesCompare/http02.json");
        }

        // Lectura robusta línea por línea, preservando UTF-8
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // Limpieza mínima: remover BOM si aparece y descartar líneas vacías
                line = line.replace("\uFEFF", "").trim();
                if (line.isEmpty()) continue;

                // Parseo del caso de prueba en formato JSON Lines (un objeto por línea)
                JsonNode testCase;
                try {
                    testCase = objectMapper.readTree(line);
                } catch (Exception ex) {
                    
                    // Log estructurado del error de parsing
                    log.error("[CASE {}] Error parseando JSON: {}", lineNumber, line, ex);

                    throw new IllegalStateException("Error parseando JSON en línea " + lineNumber + ": " + line, ex);
                }

                // Diagnóstico temprano: cada línea debe ser un objeto JSON
                assertTrue(testCase.isObject(), "Línea " + lineNumber + " — El JSON debe ser un objeto: " + testCase.toPrettyString());

                // Validación de estructura mínima requerida
                JsonNode request = testCase.get("request");
                JsonNode response = testCase.get("response");

                if (request == null || response == null) {
                     // Inspección de claves cuando falta 'request'/'response' (útil contra BOMs o espacios ocultos)
                    StringBuilder keys = new StringBuilder();
                    Iterator<String> it = testCase.fieldNames();
                    while (it.hasNext()) keys.append("[").append(it.next()).append("] ");
                    
                    //Log en caso de tener estructura invalida
                    log.warn("[CASE {}] Estructura inválida, claves: {} | contenido: {}", lineNumber, keys, testCase.toPrettyString());

                    throw new IllegalStateException(
                            "Línea " + lineNumber + " no contiene 'request' y/o 'response'. Claves vistas: " + keys +
                                    ". Contenido: " + testCase.toPrettyString()
                    );
                }

                // Extracción de datos del caso
                String url = request.get("url").asText();

                // Código de estado esperado
                int expectedStatus = response.get("status_code").asInt();
                // Encabezados esperados (no se asertan en esta versión)
                JsonNode expectedHeaders = response.get("headers");
                
                // Cuerpo JSON esperado
                JsonNode expectedBody = response.get("body");

                // Log de inicio del caso (nivel INFO)
                log.info("{}[CASE {}] Ejecutando GET {} | esperado={}{}", CYAN, lineNumber, url, expectedStatus, RESET);

                // Ejecución de la solicitud GET contra MockMvc (aceptando application/json)
                MockHttpServletResponse mockResponse = mockMvc
                        .perform(get(url).accept(MediaType.APPLICATION_JSON))
                        .andReturn()
                        .getResponse();

               
                // Reporte previo al assert del status
                if (expectedStatus != mockResponse.getStatus()) {
                    log.error("{}[CASE {}] STATUS FAIL — esperado={} | actual={} | url={}{}",
                            RED, lineNumber, expectedStatus, mockResponse.getStatus(), url, RESET);
                } else {
                    log.info("{}[CASE {}] STATUS OK — {}{}", GREEN, lineNumber, mockResponse.getStatus(), RESET);
                }               
               
                // Aserción del código de estado HTTP
                assertEquals(expectedStatus, mockResponse.getStatus(),
                        "Línea " + lineNumber + " — status esperado " + expectedStatus + " pero fue " + mockResponse.getStatus());

                // Aserción del cuerpo JSON (comparación estructural con Jackson)
                String actualBody = new String(mockResponse.getContentAsByteArray(), StandardCharsets.UTF_8);
                JsonNode actualJson = actualBody.isEmpty()
                        ? objectMapper.createObjectNode()
                        : objectMapper.readTree(actualBody);

                // Neutralización del timestamp para evitar variabilidad temporal en la comparación
                if (expectedBody.has("timestamp") && actualJson.isObject()) {
                    ((ObjectNode) actualJson).put("timestamp", "IGNORE");
                }

                // Si falla el body, logueamos diff resumido
                if (!expectedBody.equals(actualJson)) {
                    log.error("{}[CASE {}] BODY FAIL — url={}{}\nEsperado:\n{}\nActual:\n{}",
                            RED, lineNumber, url, RESET,
                            expectedBody.toPrettyString(),
                            actualJson.toPrettyString());
                } else {
                    log.info("{}[CASE {}] BODY OK{}", GREEN, lineNumber, RESET);
                }

                // Comparación exacta del JSON actual contra el esperado
                assertEquals(expectedBody, actualJson,
                        "Línea " + lineNumber + " — body esperado " + expectedBody + " pero fue " + actualJson);

                // Cierre del caso
                log.info("{}✅ Caso OK — GET {} (línea {}){}", GREEN, url, lineNumber, RESET);

            }
        }
    }
}
