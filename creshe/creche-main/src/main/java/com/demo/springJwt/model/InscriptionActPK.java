package com.demo.springJwt.model;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class InscriptionActPK {

    Long enfant;
    Long activite;
}
