package pl.es8it.mas.diagnostics.infrastructure.config;

import jakarta.validation.Validator;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.es8it.mas.diagnostics.application.port.out.VehiclePort;
import pl.es8it.mas.diagnostics.infrastructure.adapter.messaging.rabbitmq.VehicleRabbitMqAdapter;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class AdapterConfiguration {

    @Bean
    public VehiclePort vehiclePort(RabbitTemplate rabbitTemplate,
                                   AmqpAdmin amqpAdmin,
                                   JsonMapper jsonMapper,
                                   Validator validator) {

        // TODO: Pending implementation
        return new VehicleRabbitMqAdapter(rabbitTemplate, amqpAdmin, jsonMapper, validator, null);
    }
}
