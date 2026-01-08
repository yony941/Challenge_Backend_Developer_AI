
package com.hackerrank.sample.config;

import com.hackerrank.sample.model.ModelCompare;
import com.hackerrank.sample.repository.ModelCompareRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;


/**
 * Carga de datos iniciales para la base H2 al iniciar la aplicación.
 * Los productos cargados se usan en los casos de prueba de comparación.
 */
@Configuration
public class DataLoader {
  
    /**
     * Inserta dos productos de ejemplo en el repositorio al arrancar.
     */
    @Bean
    ApplicationRunner initData(ModelCompareRepository repository) {
        return args -> {
            // Especificaciones del producto 1 (ordenadas)
            Map<String, String> specs1 = new LinkedHashMap<>();
            specs1.put("CPU", "Intel i7");
            specs1.put("RAM", "16GB");
            specs1.put("GPU", "RTX 3060");

            // Especificaciones del producto 2 (ordenadas)
            Map<String, String> specs2 = new LinkedHashMap<>();
            specs2.put("Pantalla", "6.5 pulgadas");
            specs2.put("Camara", "108MP");
            specs2.put("Bateria", "5000mAh");

            // Producto 1
            repository.save(new ModelCompare(
                    1L,
                    "Laptop Gamer",
                    "https://example.com/laptop.jpg",
                    "Laptop de alto rendimiento para gaming",
                    4500.00,
                    4.8,
                    specs1
            ));

            // Producto 2
            repository.save(new ModelCompare(
                    2L,
                    "Smartphone Pro",
                    "https://example.com/smartphone.jpg",
                    "Telefono inteligente con camara avanzada",
                    1200.00,
                    4.6,
                    specs2
            ));
        };
    }
}
