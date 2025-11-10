package com.api_frete.gft.controller;

import com.api_frete.gft.domain.dto.model.FreteDTO;
import com.api_frete.gft.domain.dto.request.CepRequestDTO;
import com.api_frete.gft.domain.dto.response.CepResponseDTO;
import com.api_frete.gft.domain.dto.response.EnvioResponseDTO;
import com.api_frete.gft.domain.model.Envio;
import com.api_frete.gft.domain.services.CepService;
import com.api_frete.gft.domain.services.EnvioService;
import com.api_frete.gft.publisher.RabbitMQProcuder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Envios", description = "Operações relacionadas aos envios de pacotes")
public class EnvioController {

    private final EnvioService envioService;

    private final RabbitMQProcuder producer;


    @PreAuthorize(value = "hasRole('ADMIN')")
    @Operation(summary = "Listar todos os envios", description = "Retorna uma lista com todos os envios cadastrados.")
    @GetMapping("/envios")
    public ResponseEntity<List<Envio>> buscarTodosEnvios() {
        List<Envio> envios = envioService.listarTodosEnvios();
        return ResponseEntity.ok(envios);
    }
    @PreAuthorize(value = "hasRole('ADMIN')")
    @Operation(summary = "Buscar envio por ID", description = "Busca um envio específico pelo seu identificador único.")
    @GetMapping("/envios/{id}")
    public ResponseEntity<Envio> buscarPorId(@PathVariable String id) {
        Envio envio = envioService.buscarPorId(id);
        return ResponseEntity.ok(envio);
    }
    @PreAuthorize(value = "hasRole('ADMIN')")
    @Operation(summary = "Cadastrar novo envio", description = "Cria um novo envio e calcula o frete automaticamente.")
    @PostMapping("/envios")
    public ResponseEntity<EnvioResponseDTO> cadastrarEnvio(@RequestBody FreteDTO freteDTO) {
        Envio envio = envioService.salvarEnvio(freteDTO);

        EnvioResponseDTO envioDto = new EnvioResponseDTO(
                envio.getId(),
                envio.getNomeRemetente(),
                envio.getCepOrigem(),
                envio.getCepDestino(),
                envio.getFrete(),
                "Cálculo de frete realizado com sucesso."
        );
        producer.sendMessage(envio);
        return ResponseEntity.status(HttpStatus.CREATED).body(envioDto);
    }
    @PreAuthorize(value = "hasRole('ADMIN')")
    @Operation(summary = "Atualizar envio (PUT)", description = "Atualiza completamente um envio existente.")
    @PutMapping("/envios/{id}")
    public ResponseEntity<Envio> atualizarEnvio(
            @PathVariable String id,
            @RequestBody Envio envioAtualizado) {

        Envio atualizado = envioService.atualizarEnvioCompleto(id, envioAtualizado);
        return ResponseEntity.ok(atualizado);
    }
    @PreAuthorize(value = "hasRole('ADMIN')")
    @Operation(summary = "Atualizar envio parcialmente (PATCH)", description = "Atualiza apenas campos específicos de um envio.")
    @PatchMapping("/envios/{id}")
    public ResponseEntity<Envio> atualizarEnvioParcial(
            @PathVariable String id,
            @RequestBody Map<String, Object> campos) {

        Envio atualizado = envioService.atualizarEnvioParcial(id, campos);
        return ResponseEntity.ok(atualizado);
    }
    @PreAuthorize(value = "hasRole('ADMIN')")
    @Operation(summary = "Deletar envio", description = "Remove um envio existente da base de dados.")
    @DeleteMapping("/envios/{id}")
    public ResponseEntity<EnvioResponseDTO> deletarEnvio(@PathVariable String id) {
        Envio envio = envioService.buscarPorId(id);

        envioService.deletarEnvio(id);

        EnvioResponseDTO response = new EnvioResponseDTO(
                envio.getId(),
                envio.getNomeRemetente(),
                envio.getCepOrigem(),
                envio.getCepDestino(),
                envio.getFrete(),
                "Envio deletado da base de dados com sucesso."
        );

        return ResponseEntity.ok(response);
    }


    @Operation(summary = "Verificar existência de um envio (HEAD)",
            description = "Retorna 200 se o envio existir, sem corpo na resposta.")
    @RequestMapping(value = "/{id}", method = RequestMethod.HEAD)
    public ResponseEntity<Void> verificarExistenciaEnvio(@PathVariable String id) {
        Envio envio = envioService.buscarPorId(id);
        boolean existe = envio != null ? true : false;
        return existe
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Listar métodos suportados (OPTIONS)",
            description = "Retorna os métodos HTTP permitidos para este endpoint.")
    @RequestMapping(method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> listarMetodosSuportados() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Allow", String.join(", ",
                Set.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD")));
        return new ResponseEntity<>(headers, HttpStatus.OK);
    }
}
