package com.api_frete.gft.domain.services.client;

import com.api_frete.gft.domain.dto.response.FreteReponse;
import com.api_frete.gft.domain.dto.request.FreteRequest;
import feign.Headers;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@Component
@FeignClient(name = "freteClient", url = "${melhor.envio.link}")
public interface FreteClient {

    @PostMapping(value = "/calculate")
    @Headers({
            "Accept: application/json",
            "Content-Type: application/json",
            "User-Agent: Aplicacao felipep1424@gmail.com"
    })
    List<FreteReponse> calcularFrete(@RequestBody FreteRequest freteRequest, @RequestHeader("Authorization") String token);
}
