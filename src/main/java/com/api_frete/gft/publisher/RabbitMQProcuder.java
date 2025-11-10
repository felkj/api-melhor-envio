package com.api_frete.gft.publisher;

import com.api_frete.gft.domain.model.Envio;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;



@Service
@RequiredArgsConstructor
public class RabbitMQProcuder {

    @Value("${rabbitmq.exchange.name}")
    private String exchange;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    private final ObjectMapper objectMapper;

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMQProcuder.class);

    private final RabbitTemplate rabbitTemplate;

    public void sendMessage(Envio envio){
        try {
            String message = objectMapper.writeValueAsString(envio);
            LOGGER.info(String.format("Envio registrado -> %s", envio));
            rabbitTemplate.convertAndSend(exchange, routingKey, message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }


    }

}
