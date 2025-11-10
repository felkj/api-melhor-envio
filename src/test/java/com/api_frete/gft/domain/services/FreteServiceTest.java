package com.api_frete.gft.domain.services;

import com.api_frete.gft.domain.dto.model.FreteDTO;
import com.api_frete.gft.domain.dto.response.FreteReponse;
import com.api_frete.gft.domain.model.Frete;
import com.api_frete.gft.domain.services.client.FreteClient;
import com.api_frete.gft.exceptions.InvalidMetricsExceptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FreteServiceTest {

    private FreteClient freteClient;   // Mock
    private CepService cepService;
    private FreteService freteService; //Classe real sendo testada

    @BeforeEach
    void setUp() {
        freteClient = mock(FreteClient.class);
        cepService = mock(CepService.class);

        freteService = new FreteService(freteClient, cepService);
    }
    @Test
    @DisplayName("Deve retornar valores corretos de PAC e SEDEX quando ambos existirem")
    void deveRetornarFreteComPacESedex() {
        FreteDTO dto = new FreteDTO("Felipe Silva",
                "Lagoa do Campelo",
                "08295230",
                "01002001",
                12,
                4,
                17,
                0.3);

        when(cepService.isValidCep(any())).thenReturn(true);
        FreteReponse pac = new FreteReponse("PAC", 13.99, 7, null);
        FreteReponse sedex = new FreteReponse("SEDEX", 32.54, 3, null);

        when(freteClient.calcularFrete(any(), anyString()))
                .thenReturn(List.of(pac, sedex));

        Frete resultado = freteService.getJsonBodyFromMelhorEnvio(dto, "String qualquer");

        assertNotNull(resultado);
        assertEquals(13.99, resultado.getValorPAC());
    }

    @Test
    @DisplayName("Deve retornar exception quando cep for inválido")
    void deveRetornarExceptionQuandoCepInvalido(){
        FreteDTO dto = new FreteDTO("Felipe Silva",
                "Lagoa do Campelo",
                "08295230",
                "01002001",
                12,
                4,
                17,
                0.3);
        when(cepService.isValidCep(dto.cepOrigem())).thenReturn(false);
        when(cepService.isValidCep(dto.cepDestino())).thenReturn(false);

        FreteReponse pac = new FreteReponse("PAC", 13.99, 7, null);
        FreteReponse sedex = new FreteReponse("SEDEX", 32.54, 3, null);

        when(freteClient.calcularFrete(any(), anyString()))
                .thenReturn(List.of(pac, sedex));


        assertThrows(InvalidMetricsExceptions.class,
                () -> freteService.getJsonBodyFromMelhorEnvio(dto, "String qualquer"));
    }

    @Test
    @DisplayName("deve retornar excessão de erro caso campo error venha diferente de null")
    void deveRetornarExceptionQuandoError(){
        FreteDTO dto = new FreteDTO("Felipe Silva",
                "Lagoa do Campelo",
                "08295230",
                "01002001",
                12,
                4,
                17,
                0.3);
        when(cepService.isValidCep(dto.cepOrigem())).thenReturn(true);
        when(cepService.isValidCep(dto.cepDestino())).thenReturn(true);

        FreteReponse pac = new FreteReponse("PAC", 13.99, 7, "afafafafaf");
        FreteReponse sedex = new FreteReponse("SEDEX", 32.54, 3, null);

        when(freteClient.calcularFrete(any(), anyString()))
                .thenReturn(List.of(pac, sedex));

        assertThrows(InvalidMetricsExceptions.class,
                () -> freteService.getJsonBodyFromMelhorEnvio(dto, "String qualquer"));
    }
}