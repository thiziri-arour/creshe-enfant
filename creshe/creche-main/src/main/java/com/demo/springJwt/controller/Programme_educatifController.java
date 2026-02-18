package com.demo.springJwt.controller;

import com.demo.springJwt.model.Programme_educatif;
import com.demo.springJwt.service.Programme_educatifService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/programmes")
public class Programme_educatifController {

    @Autowired
    private Programme_educatifService programmeService;

    @PostMapping
    public ResponseEntity<Programme_educatif> saveProgramme(@RequestBody Programme_educatif programme) {
        return new ResponseEntity<>(programmeService.saveProgramme(programme), HttpStatus.CREATED);
    }

    @GetMapping
    public List<Programme_educatif> getAllProgrammes() {
        return programmeService.getAllProgrammes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Programme_educatif> getProgrammeById(@PathVariable Long id) {
        Programme_educatif programme = programmeService.getProgrammeById(id);
        return ResponseEntity.ok(programme);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Programme_educatif> updateProgramme(@PathVariable Long id, @RequestBody Programme_educatif programme) {
        programme.setIdPro(id);
        Programme_educatif updatedProgramme = programmeService.updateProgramme(programme);
        return ResponseEntity.ok(updatedProgramme);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProgramme(@PathVariable Long id) {
        programmeService.deleteProgramme(id);
        return new ResponseEntity<>("Programme deleted successfully", HttpStatus.OK);
    }
}