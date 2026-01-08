package com.hackerrank.sample.model;

import java.io.Serializable;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.util.LinkedHashMap;
import java.util.Map;


/**
 * Entidad JPA que modela un producto para la funcionalidad de comparación.
 * Incluye campos requeridos: nombre, URL de imagen, descripción,
 * precio, calificación y especificaciones técnicas como pares clave-valor.
 */

@Entity
public class ModelCompare implements Serializable {
    
    /** Identificador único del modelo. */
    @Id
    private Long id;
    
    /** Nombre del producto (campo expuesto como 'name' en la API). */
    private String name;   
     
    /** URL pública a la imagen representativa del producto. */
    private String imageUrl;

    /** Descripción breve del producto. */
    private String description;

    /** Precio del producto (se usa Double por simplicidad en este ejercicio). */
    private Double price;

    /** Calificación del producto (escala decimal). */
    private Double rating;  
    
    
    /**
     * Especificaciones técnicas del producto, preservando orden de inserción.
     * Se mapea como colección embebida por JPA en H2.
     */
    @ElementCollection
    private Map<String, String> specifications = new LinkedHashMap<>();

    /** Constructor vacío requerido por JPA. */
    public ModelCompare() {
    }

    /** Constructor mínimo (id y nombre). */
    public ModelCompare(Long id, String name) {
        this.id = id;
        this.name = name;
    }

     /** Constructor extendido para inicializar todos los campos de comparación. */
    public ModelCompare(Long id, String name, String imageUrl, String description,
                 Double price, Double rating, Map<String, String> specifications) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
        this.description = description;
        this.price = price;
        this.rating = rating;
        this.specifications = specifications;
    }


    // Getters/Setters estándar
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Map<String, String> getSpecifications() { return specifications; }
    public void setSpecifications(Map<String, String> specifications) { this.specifications = specifications; }


}
