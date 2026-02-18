package com.demo.springJwt.controller;


import java.util.List;

import org.apache.el.stream.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.demo.springJwt.model.Examen;
import com.demo.springJwt.service.ExamenService;



@RestController
@RequestMapping("/examens")
public class ExamenController {

    @Autowired
    private ExamenService examenService;

    @GetMapping("/all")
    public List<Examen> getAllExamens() {
        return examenService.getAllExamens();
    }

    // @GetMapping("/{id}")
    // public ResponseEntity<Examen> getExamenById(@PathVariable Long id) {
    //     Optional<Examen> examen = examenService.getExamenById(id);
    //     return examen.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    // }

    @PostMapping("/add")
    public Examen addExamen(@RequestBody Examen examen) {
        return examenService.addExamen(examen);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteExamen(@PathVariable Long id) {
        examenService.deleteExamen(id);
    }
}