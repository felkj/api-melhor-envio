package com.api_frete.gft.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Frete {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private double valorPAC;
    private int prazoPAC;
    private double valorSEDEX;
    private int prazoSEDEX;

}
