package com.api_frete.gft.domain.services;

import com.api_frete.gft.domain.dto.model.FreteDTO;
import com.api_frete.gft.domain.model.Envio;
import com.api_frete.gft.domain.model.Frete;
import com.api_frete.gft.domain.repository.EnvioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnvioServiceTest {

    @Mock
    private EnvioRepository envioRepository;

    @Mock
    private FreteService freteService;

    @InjectMocks
    private EnvioService envioService;

    @Value("${melhor.envio.api.key}")
    private String TOKEN;

    @Test
    @DisplayName("Verifica se o método buscarPorId retorna o objeto corretamente")
    void verificaSeBuscarPorIdRetornaObjetoDTO() {
        Envio envio = new Envio("fafaaaffef",
                "Felipe",
                "135513515",
                "523235566",
                new Frete("qfewfwfwf", 99.99, 9, 88.90, 6));

        when(envioRepository.findById(anyString())).thenReturn(Optional.of(envio));

        Envio resultado = envioService.buscarPorId("qualquer");

        assertNotNull(resultado);
        assertEquals("Felipe", resultado.getNomeRemetente());
    }

    @Test
    @DisplayName("Verifica se listarTodosEnvios retorna lista corretamente")
    void verificaSeRetornaListaCorretamente() {
        Envio envio = new Envio("fafaaaffef",
                "Felipe",
                "135513515",
                "523235566",
                new Frete("qfewfwfwf", 99.99, 9, 88.90, 6));

        when(envioRepository.findAll()).thenReturn(List.of(envio));

        List<Envio> resultado = envioService.listarTodosEnvios();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Felipe", resultado.get(0).getNomeRemetente());
    }

    @Test
    @DisplayName("Deve salvar o envio com frete calculado")
    void deveSalvarObjetoEnvioPreenchido() {
        FreteDTO freteDTO = new FreteDTO(
                "Felipe Pereira",
                "aaefafqafqf",
                "01001000",
                "20040030",
                44.0,
                5.6,
                7.7,
                8
        );

        Frete freteSimulado = new Frete("qfewfwfwf", 99.99, 9, 88.90, 6);

        when(freteService.getJsonBodyFromMelhorEnvio(freteDTO, TOKEN)).thenReturn(freteSimulado);
        when(envioRepository.save(any(Envio.class))).thenAnswer(inv -> inv.getArgument(0));

        Envio resultado = envioService.salvarEnvio(freteDTO);

        assertNotNull(resultado);
        assertEquals("Felipe Pereira", resultado.getNomeRemetente());
        assertEquals("01001000", resultado.getCepOrigem());
        assertEquals("20040030", resultado.getCepDestino());
        assertEquals(freteSimulado, resultado.getFrete());
    }
}
