package com.hackerrank.sample.controller;

import com.hackerrank.sample.model.Model;
import com.hackerrank.sample.model.ModelCompare;
import com.hackerrank.sample.service.ModelService;
import com.hackerrank.sample.service.ModelServiceImpl;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.websocket.server.PathParam;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

@RestController
public class ModelController {
    @Autowired
    private ModelService modelService;

    @GetMapping("/")
    @ResponseBody
    public String home() {
        return "Default Java 21 Project Home Page";
    }

    @RequestMapping(value = "/model", method = RequestMethod.POST, consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public void createNewModel(@RequestBody @Valid Model model) {
        //Se corrije y agrega llamado al servicio y metodo correcto
        modelService.createModel(model);
    }

    @RequestMapping(value = "/erase", method = RequestMethod.DELETE)
    @ResponseStatus(HttpStatus.OK)
    public void deleteAllModels() {
        //Se corrije y agrega llamado al servicio y metodo correcto
        modelService.deleteAllModels();
    }

    @RequestMapping(value = "/model/{id}", method = RequestMethod.DELETE)
    @ResponseStatus(HttpStatus.OK)
    public void deleteModelById(@PathVariable Long id) {
        //Se corrije y agrega llamado al servicio y metodo correcto
        modelService.deleteModelById(id);
    }

    @RequestMapping(value = "/model", method = RequestMethod.GET)
    @ResponseStatus(HttpStatus.OK)
    public List<Model> getAllModels() {
        //Se corrije y agrega llamado al servicio y metodo correcto
        return modelService.getAllModels();
    }

    @RequestMapping(value = "/model/{id}", method = RequestMethod.GET)
    @ResponseStatus(HttpStatus.OK)
    public Model getModelById(@PathVariable Long id) {
        //Se corrije y agrega llamado al servicio y metodo correcto
        return modelService.getModelById(id);
    }

    
    /**
     * Endpoint REST para comparación de modelos por IDs.
     * Recibe los IDs como parte de la ruta separados por comas (ej: /model/compare/1,2).
     */
    @RequestMapping(value = "/model/compare/{ids}", method =  RequestMethod.GET)
    @ResponseStatus(HttpStatus.OK)
    public List<ModelCompare> getModelByIds (@PathVariable List<Long> ids){
        // Delegación al servicio de dominio; el servicio valida reglas y existencia
        return modelService.getModelByIds(ids);
    }
    
}
