package com.api_frete.gft.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String nomeRemetente;
    private String cepOrigem;
    private String cepDestino;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "frete_id")
    private Frete frete;

    public void setFrete(String id, double valorPac, int prazoPac, double valorSedex, int prazoSedex) {
    }
}
