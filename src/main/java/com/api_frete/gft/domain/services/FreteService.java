package com.api_frete.gft.domain.services;

import com.api_frete.gft.domain.dto.model.FreteDTO;
import com.api_frete.gft.domain.dto.model.PackageInfo;
import com.api_frete.gft.domain.dto.model.PostalCode;
import com.api_frete.gft.domain.dto.request.FreteRequest;
import com.api_frete.gft.domain.dto.response.FreteReponse;
import com.api_frete.gft.domain.model.Frete;
import com.api_frete.gft.domain.services.client.FreteClient;
import com.api_frete.gft.exceptions.InvalidMetricsExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class FreteService {

    private final FreteClient freteClient;

    private final CepService cepService;

    public Frete getJsonBodyFromMelhorEnvio(FreteDTO freteDTO, String token){

        if(!cepService.isValidCep(freteDTO.cepOrigem())){
            throw new InvalidMetricsExceptions("O Cep que digitou é inválido "+freteDTO.cepOrigem());
        }
        if(!cepService.isValidCep(freteDTO.cepDestino())){
            throw new InvalidMetricsExceptions("O Cep que digitou é inválido "+freteDTO.cepDestino());
        }

        Stream.of(
                freteDTO.nomeRemetente(),
                freteDTO.endereco(),
                freteDTO.cepOrigem(),
                freteDTO.cepDestino(),
                freteDTO.alturaCaixa(),
                freteDTO.larguraCaixa(),
                freteDTO.comprimentoCaixa(),
                freteDTO.pesoCaixa()
        ).forEach(value -> {
            if (value == null) {
                throw new NullPointerException("Campos obrigatórios não podem ser nulos");
            }

            if (value instanceof String s && s.isBlank()) {
                throw new NullPointerException("Campos obrigatórios não podem estar vazios");
            }

            if (value instanceof Number n) {
                double v = n.doubleValue();
                if (v <= 0) {
                    throw new NullPointerException("Campos numéricos devem ser maiores que zero");
                }
            }
        });

        FreteRequest body = new FreteRequest(
                new PostalCode(freteDTO.cepOrigem()),
                new PostalCode(freteDTO.cepDestino()),
                new PackageInfo(
                        freteDTO.larguraCaixa(),
                        freteDTO.alturaCaixa(),
                        freteDTO.comprimentoCaixa(),
                        freteDTO.pesoCaixa()
                )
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

        Frete frete = new Frete();

        if(pac != null && sedex != null){
            frete.setValorPAC(pac.price());
            frete.setPrazoPAC(pac.delivery_time());
            frete.setValorSEDEX(sedex.price());
            frete.setPrazoSEDEX(sedex.delivery_time());
        }
        return frete;
    }
}
