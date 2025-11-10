package com.api_frete.gft.domain.services;

import com.api_frete.gft.domain.dto.model.PackageInfo;
import com.api_frete.gft.domain.dto.model.PostalCode;
import com.api_frete.gft.domain.dto.request.CepRequestDTO;
import com.api_frete.gft.domain.dto.request.FreteRequest;
import com.api_frete.gft.domain.dto.response.CepResponseDTO;
import com.api_frete.gft.domain.dto.response.FreteReponse;
import com.api_frete.gft.domain.services.client.FreteClient;
import com.api_frete.gft.domain.services.client.ViaCepClient;
import com.api_frete.gft.exceptions.InvalidMetricsExceptions;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CepService {

    @Autowired
    ViaCepClient viaCepClient;

    @Autowired
    FreteClient freteClient;


    public boolean isValidCep(String cep){
        cep = cep.trim().replace("-", "");
        if (!cep.matches("\\d{8}")) {
            return false;
        }
        Map<String, Object> response = viaCepClient.buscaCep(cep);

        return response != null && !response.containsKey("erro");
    }

    public CepResponseDTO calcularFrete(CepRequestDTO cepRequestDTO, String token){

        if(!isValidCep(cepRequestDTO.cepOrigem())){
            throw new InvalidMetricsExceptions("O CEP que informou não é válido "+cepRequestDTO.cepOrigem());
        }
        if(!isValidCep(cepRequestDTO.cepDestino())){
            throw new InvalidMetricsExceptions("O CEP que informou não é válido "+cepRequestDTO.cepDestino());
        }

        FreteRequest body = new FreteRequest(
                new PostalCode(cepRequestDTO.cepOrigem()),
                new PostalCode(cepRequestDTO.cepDestino()),
                new PackageInfo()
        );
        List<FreteReponse> response = freteClient.calcularFrete(body, "Bearer "+token);

        FreteReponse pac = response.stream()
                .filter(r -> r.name().equalsIgnoreCase("PAC"))
                .findFirst()
                .orElse(null);

        FreteReponse sedex = response.stream()
                .filter(r -> r.name().equalsIgnoreCase("SEDEX"))
                .findFirst()
                .orElse(null);

        if (pac.error() != null) {
            throw new InvalidMetricsExceptions(pac.error());
        }
        if (sedex.error() != null) {
            throw new InvalidMetricsExceptions(sedex.error());
        }

        CepResponseDTO cepResponseDTO = new CepResponseDTO();

        if(pac != null && sedex != null){
            cepResponseDTO.setCepOrigem(cepRequestDTO.cepOrigem());
            cepResponseDTO.setCepDestino(cepRequestDTO.cepDestino());
            cepResponseDTO.setValorPac(pac.price());
            cepResponseDTO.setPrazoPac(pac.delivery_time());
            cepResponseDTO.setValorSedex(sedex.price());
            cepResponseDTO.setPrazoSedex(sedex.delivery_time());
        }
        return cepResponseDTO;
    }

}
