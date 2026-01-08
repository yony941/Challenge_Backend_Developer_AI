package com.hackerrank.sample.service;

import com.hackerrank.sample.model.Model;
import com.hackerrank.sample.model.ModelCompare;
import java.util.List;


/**
 * Servicio de dominio para operaciones sobre ModelCompar && Models
 */
public interface ModelService {
    void deleteAllModels();

    void deleteModelById(Long id);

    void createModel(Model model);

    Model getModelById(Long id);

    List<Model> getAllModels();

    /**
     * Obtiene una lista de modelos para comparación, respetando el orden de los IDs.
     *
     * @param ids lista de identificadores (mínimo 2)
     * @return lista de ModelCompare
     */
    List<ModelCompare> getModelByIds(List<Long> ids);
}
