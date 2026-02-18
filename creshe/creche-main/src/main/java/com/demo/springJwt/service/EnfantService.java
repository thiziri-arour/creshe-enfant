package com.demo.springJwt.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.demo.springJwt.model.ChildDto;
import com.demo.springJwt.model.Enfant;
import com.demo.springJwt.model.Parent;
import com.demo.springJwt.repository.EnfantRepository;
import com.demo.springJwt.repository.ParentRepository;

import java.util.List;
import java.util.Optional;

@Service
public class EnfantService {

    @Autowired
    private EnfantRepository enfantRepository;

@Autowired
private ParentRepository parentRepository;

    public List<Enfant> getAllEnfants() {
        return enfantRepository.findAll();
    }

    public Optional<Enfant> getEnfantById(Long id) {
        return enfantRepository.findById(id);
    }
    
    public ChildDto convertToDto(Enfant enfant) {
        ChildDto childDto = new ChildDto();
        childDto.setIdEn(enfant.getIdEn());
        childDto.setFirstName(enfant.getFirstName());
        childDto.setLastName(enfant.getLastName());
        childDto.setBirth(enfant.getBirth());
        childDto.setGender(enfant.getGender());
        childDto.setAssurence(enfant.getAssurence());
        childDto.setMedicale(enfant.getMedicale());
        childDto.setCertifica(enfant.getCertifica());
        childDto.setIdEn(enfant.getIdEn());
        return childDto;
    }
    public Enfant addEnfant(ChildDto enfant) {
    
Parent parent=parentRepository.findById(enfant.getIdp()).get();
Enfant enfant2=Enfant.builder()
.firstName(enfant.getFirstName())
.lastName(enfant.getLastName())
.birth(enfant.getBirth()).
gender(enfant.getGender())
.assurence(enfant.getAssurence())
.certifica(enfant.getCertifica())
.medicale(enfant.getMedicale()).parent(parent)
.build();

enfantRepository.save(enfant2);
parent.getEnfant().add(enfant2);

parentRepository.save(parent);



        return enfant2;
    }

    public void deleteEnfant(Long id) {
        enfantRepository.deleteById(id);
    }

    
}