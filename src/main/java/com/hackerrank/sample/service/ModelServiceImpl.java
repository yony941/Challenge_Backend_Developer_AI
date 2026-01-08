package com.hackerrank.sample.service;

import com.hackerrank.sample.exception.BadResourceRequestException;
import com.hackerrank.sample.exception.NoSuchResourceFoundException;
import com.hackerrank.sample.model.Model;
import com.hackerrank.sample.model.ModelCompare;
import com.hackerrank.sample.repository.ModelCompareRepository;
import com.hackerrank.sample.repository.ModelRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("modelService")
public class ModelServiceImpl implements ModelService {
    @Autowired
    private ModelRepository modelRepository;

    //Se inyecta dependencia del nuevo repositorio basado en modelCompare
    @Autowired
    private ModelCompareRepository modelCompareRepository;

    @Override
    public void deleteAllModels() {
        modelRepository.deleteAllInBatch();
    }

    @Override
    public void deleteModelById(Long id) {
        modelRepository.deleteById(id);
    }

    @Override
    public void createModel(Model model) {
        Optional<Model> existingModel = modelRepository.findById(model.getId());

        if (existingModel.isPresent()) {
            throw new BadResourceRequestException("Model with same id exists.");
        }

        modelRepository.save(model);
    }

    @Override
    public Model getModelById(Long id) {
        Optional<Model> model = modelRepository.findById(id);

        if (model.isEmpty()) {
            throw new NoSuchResourceFoundException("No model with given id found.");
        }

        return model.get();
    }

    @Override
    public List<Model> getAllModels() {
        return modelRepository.findAll();
    }

    /**
     * Implementación de ModelService con respaldo JPA/H2.
     * Valida reglas de negocio y traduce ausencias de datos a excepciones de dominio.
     */
    @Override
    public List<ModelCompare> getModelByIds(List<Long> ids){

        // Regla de negocio: se requieren al menos dos IDs para comparar
        if (ids == null || ids.size() < 2) {
            throw new BadResourceRequestException("At least two ids are required for comparison.");
        }

        // Recolección ordenada de modelos según el orden de entrada
        List<ModelCompare> models = new ArrayList<>();

        // Búsqueda individual por ID; si alguno no existe, se informa con 404
        for (Long id : ids){
              Optional<ModelCompare> model = modelCompareRepository.findById(id);
                if(model.isEmpty()){
                    throw new NoSuchResourceFoundException("Model with ID " + id + " was not found.");
                }
                models.add(model.get());
            }
        return models;
    }
}
