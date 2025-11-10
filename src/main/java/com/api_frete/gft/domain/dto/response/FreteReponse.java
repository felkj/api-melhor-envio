package com.api_frete.gft.domain.dto.response;

public record FreteReponse(String name,
                           double price,
                           int delivery_time,
                           String error) {
}
