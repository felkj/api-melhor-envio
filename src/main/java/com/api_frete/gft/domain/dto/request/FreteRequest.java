package com.api_frete.gft.domain.dto.request;

import com.api_frete.gft.domain.dto.model.PackageInfo;
import com.api_frete.gft.domain.dto.model.PostalCode;
import com.fasterxml.jackson.annotation.JsonProperty;

public record FreteRequest(PostalCode from,
                           PostalCode to,
                           @JsonProperty("package") PackageInfo packageInfo
) { }
