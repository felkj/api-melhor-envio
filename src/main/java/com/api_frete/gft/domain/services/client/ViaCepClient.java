package com.api_frete.gft.domain.services.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@Component
@FeignClient(name = "viacep", url = "${via.cep.link}")
public interface ViaCepClient {
    @GetMapping("/{cep}/json")
    Map<String, Object> buscaCep(@PathVariable("cep") String cep);
}
