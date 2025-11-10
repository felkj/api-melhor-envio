package com.api_frete.gft.domain.dto.model;

public record FreteDTO(String nomeRemetente,
                       String endereco,
                       String cepOrigem,
                       String cepDestino,
                       double larguraCaixa,
                       double alturaCaixa,
                       double comprimentoCaixa,
                       double pesoCaixa
) {
}
