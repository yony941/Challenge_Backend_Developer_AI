package com.hackerrank.sample.repository;

import com.hackerrank.sample.model.Model;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio JPA para la entidad ModelCompare.
 * Permite CRUD y consultas por ID en H2 (persistencia en memoria).
 */
@Repository("modelRepository")
public interface ModelRepository extends JpaRepository<Model, Long> {
    @Transactional
    void deleteById(Long id);
}
