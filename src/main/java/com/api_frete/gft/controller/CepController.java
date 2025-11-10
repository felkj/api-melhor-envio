package com.api_frete.gft.controller;

import com.api_frete.gft.domain.dto.request.CepRequestDTO;
import com.api_frete.gft.domain.dto.response.CepResponseDTO;
import com.api_frete.gft.domain.services.CepService;
import com.api_frete.gft.domain.services.EnvioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Cálculo de Frete", description = "Simule e calcule o frete entre dois CEPs.")
public class CepController {

    private final CepService cepService;
    private final EnvioService envioService;

    @PreAuthorize(value = "hasRole('USER')")
    @Operation(summary = "Calcular frete", description = "Realiza o cálculo de frete com base nos CEPs informados.")
    @PostMapping("/calculo-frete")
    public ResponseEntity<CepResponseDTO> calcularFrete(@RequestBody CepRequestDTO cepRequestDTO) {
        CepResponseDTO dto = cepService.calcularFrete(cepRequestDTO, envioService.getToken());
        return ResponseEntity.ok(dto);
    }
}
