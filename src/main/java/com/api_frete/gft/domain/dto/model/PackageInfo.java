package com.api_frete.gft.domain.dto.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PackageInfo {
        double height;
        double width;
        double lenght;
        double weight;
}
