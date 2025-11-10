package com.api_frete.gft.domain.dto.model;

import com.api_frete.gft.domain.model.Roles;

import java.util.List;

public record RegisterDTO(String login, String password, List<Roles> role) {
}
