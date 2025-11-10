package com.api_frete.gft.domain.services;

import com.api_frete.gft.domain.dto.model.FreteDTO;
import com.api_frete.gft.domain.dto.request.CepRequestDTO;
import com.api_frete.gft.domain.dto.response.CepResponseDTO;
import com.api_frete.gft.domain.model.Envio;
import com.api_frete.gft.domain.model.Frete;
import com.api_frete.gft.domain.repository.EnvioRepository;
import com.api_frete.gft.exceptions.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class EnvioService {

    @Autowired
    private EnvioRepository envioRepository;
    @Autowired
    private FreteService freteService;
    @Autowired
    private CepService cepService;



    @Getter
    @Value("${melhor.envio.api.key}")
    private String token;

    public Envio buscarPorId(String id){
        return envioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Não existe envio com este ID."));
    }
    public List<Envio> listarTodosEnvios(){
        return envioRepository.findAll();
    }

    @Transactional
    public Envio salvarEnvio(FreteDTO freteDTO){
        Frete frete = freteService.getJsonBodyFromMelhorEnvio(freteDTO, token);
        Envio envio = new Envio();
        envio.setNomeRemetente(freteDTO.nomeRemetente());
        envio.setCepOrigem(freteDTO.cepOrigem());
        envio.setCepDestino(freteDTO.cepDestino());
        envio.setFrete(frete);

        return envioRepository.save(envio);
    }
    @Transactional
    public Envio atualizarEnvioParcial(String id, Map<String, Object> campos){
        Envio existente = envioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Envio não encontrado"));

        String cepOrigemAntigo = existente.getCepOrigem();
        String cepDestinoAntigo = existente.getCepDestino();

        campos.forEach((chave, valor) -> {
            Field field = ReflectionUtils.findField(Envio.class, chave);
            if (field != null && !field.getName().equals("id") && !field.getName().equals("frete")) {
                field.setAccessible(true);
                ReflectionUtils.setField(field, existente, valor);
            }
        });

        boolean cepOrigemMudou = !Objects.equals(cepOrigemAntigo, existente.getCepOrigem());
        boolean cepDestinoMudou = !Objects.equals(cepDestinoAntigo, existente.getCepDestino());

        if (cepOrigemMudou || cepDestinoMudou) {
            CepRequestDTO cepRequestDTO = new CepRequestDTO(
                    existente.getCepOrigem(),
                    existente.getCepDestino()
            );

            CepResponseDTO cepResponseDTO = cepService.calcularFrete(cepRequestDTO, token);

            Frete frete = existente.getFrete();
            frete.setValorPAC(cepResponseDTO.getValorPac());
            frete.setPrazoPAC(cepResponseDTO.getPrazoPac());
            frete.setValorSEDEX(cepResponseDTO.getValorSedex());
            frete.setPrazoSEDEX(cepResponseDTO.getPrazoSedex());
        }

        return envioRepository.save(existente);
    }

    @Transactional
    public Envio atualizarEnvioCompleto(String id, Envio envioAtualizado){
        Envio existente = envioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Envio não encontrado"));

        envioAtualizado.setId(existente.getId());

        boolean cepOrigemMudou = !Objects.equals(existente.getCepOrigem(), envioAtualizado.getCepOrigem());
        boolean cepDestinoMudou = !Objects.equals(existente.getCepDestino(), envioAtualizado.getCepDestino());

        if (cepOrigemMudou || cepDestinoMudou) {
            CepRequestDTO cepRequestDTO = new CepRequestDTO(
                    envioAtualizado.getCepOrigem(),
                    envioAtualizado.getCepDestino()
            );

            CepResponseDTO cepResponseDTO = cepService.calcularFrete(cepRequestDTO, token);

            Frete frete = existente.getFrete();
            frete.setValorPAC(cepResponseDTO.getValorPac());
            frete.setPrazoPAC(cepResponseDTO.getPrazoPac());
            frete.setValorSEDEX(cepResponseDTO.getValorSedex());
            frete.setPrazoSEDEX(cepResponseDTO.getPrazoSedex());

            envioAtualizado.setFrete(frete);
        } else {
            envioAtualizado.setFrete(existente.getFrete());
        }

        return envioRepository.save(envioAtualizado);
    }

    public void deletarEnvio(String id){
        Envio envio = envioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Envio não encontrado"));
        envioRepository.delete(envio);
    }

}
