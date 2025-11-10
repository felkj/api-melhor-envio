package com.api_frete.gft.domain.repository;

import com.api_frete.gft.domain.model.Envio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnvioRepository extends JpaRepository<Envio, String> {

    Optional<Envio> findById(String id);

}
