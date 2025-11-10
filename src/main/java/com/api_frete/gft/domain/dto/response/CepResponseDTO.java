package com.api_frete.gft.domain.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CepResponseDTO {
    private String cepOrigem;
    private String cepDestino;
    private double valorPac;
    private int prazoPac;
    private double valorSedex;
    private int prazoSedex;

}
