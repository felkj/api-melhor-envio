package com.api_frete.gft.domain.services;

import com.api_frete.gft.domain.dto.request.CepRequestDTO;
import com.api_frete.gft.domain.dto.request.FreteRequest;
import com.api_frete.gft.domain.dto.response.CepResponseDTO;
import com.api_frete.gft.domain.dto.response.FreteReponse;
import com.api_frete.gft.domain.services.client.FreteClient;
import com.api_frete.gft.domain.services.client.ViaCepClient;
import com.api_frete.gft.exceptions.InvalidMetricsExceptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CepServiceTest {

    @Mock
    FreteClient freteClient;

    @Mock
    ViaCepClient viaCepClient;

    @InjectMocks
    CepService cepService;

    private final String TOKEN = "meu_token_teste";

    @Test
    @DisplayName("Retorna false quando erro no response")
    void deveRetornarFalseQuandoErroNoResponse() {
        when(viaCepClient.buscaCep(anyString())).thenReturn(Map.of("erro", true));
        assertFalse(cepService.isValidCep("99999999"));
    }

    @Test
    @DisplayName("Deve calcular o Frete com sucesso")
    void deveCalcularFreteComSucesso() {

        CepRequestDTO request = new CepRequestDTO("01001000", "22041001");

        FreteReponse pac = new FreteReponse("PAC", 20.00,  5, null);
        FreteReponse sedex = new FreteReponse("SEDEX", 30.00, 2, null);

        when(freteClient.calcularFrete(any(FreteRequest.class), eq("Bearer " + TOKEN)))
                .thenReturn(List.of(pac, sedex));

        CepResponseDTO response = cepService.calcularFrete(request, TOKEN);

        assertEquals(20.00, response.getValorPac());
        assertEquals(5, response.getPrazoPac());
        assertEquals(30.00, response.getValorSedex());
        assertEquals(2, response.getPrazoSedex());
    }

    @Test
    @DisplayName("Lança exceção quando pac tem erro")
    void deveLancarExcecaoQuandoCepOrigemInvalido() {
        CepRequestDTO request = new CepRequestDTO("abc", "22041001");

        assertThrows(InvalidMetricsExceptions.class, () ->
                cepService.calcularFrete(request, TOKEN)
        );
    }

    @Test
    @DisplayName("Lança exceção quando sedex tem erro")
    void deveLancarExcecaoQuandoPacTemErro() {
        CepRequestDTO request = new CepRequestDTO("01001000", "22041001");

        FreteReponse pac = new FreteReponse("PAC", 20.00,  5, "erro de volume");
        FreteReponse sedex = new FreteReponse("SEDEX", 0, 1, null);

        when(freteClient.calcularFrete(any(FreteRequest.class), eq("Bearer " + TOKEN)))
                .thenReturn(List.of(pac, sedex));

        assertThrows(InvalidMetricsExceptions.class, () ->
                cepService.calcularFrete(request, TOKEN)
        );
    }

    @Test
    void deveLancarExcecaoQuandoSedexTemErro() {
        CepRequestDTO request = new CepRequestDTO("01001000", "22041001");

        FreteReponse pac = new FreteReponse("PAC", 20.00,  5, null);
        FreteReponse sedex = new FreteReponse("SEDEX", 0, 1, "erro de volume");

        when(freteClient.calcularFrete(any(FreteRequest.class), eq("Bearer " + TOKEN)))
                .thenReturn(List.of(pac, sedex));

        assertThrows(InvalidMetricsExceptions.class, () ->
                cepService.calcularFrete(request, TOKEN)
        );
    }
}
