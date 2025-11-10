package com.api_frete.gft.domain.dto.response;

import com.api_frete.gft.domain.model.Frete;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class EnvioResponseDTO{
       private String id;
       private String nomeRemetente;
       private String cepOrigem;
       private String cepDestino;
       private Frete frete;
       private String mensagem;
}

