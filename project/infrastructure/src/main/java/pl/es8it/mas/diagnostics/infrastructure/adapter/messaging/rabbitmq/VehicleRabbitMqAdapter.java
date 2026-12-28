package pl.es8it.mas.diagnostics.infrastructure.adapter.messaging.rabbitmq;

import jakarta.validation.Validator;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import pl.es8it.mas.contract.vehicle.dto.VehicleIgnitionResponseDTO;
import pl.es8it.mas.core.infrastructure.web.rest.error.MasInternalServerException;
import pl.es8it.mas.core.infrastructure.web.rest.error.MasServiceTimeoutException;
import pl.es8it.mas.core.infrastructure.web.rest.error.MasServiceUnavailableException;
import pl.es8it.mas.diagnostics.application.port.out.VehiclePort;
import pl.es8it.mas.diagnostics.domain.model.Ignition;
import pl.es8it.mas.diagnostics.domain.model.IgnitionStatus;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static pl.es8it.mas.contract.vehicle.VehicleTopics.EXCHANGE;
import static pl.es8it.mas.contract.vehicle.VehicleTopics.IGNITION_ERROR;
import static pl.es8it.mas.contract.vehicle.VehicleTopics.IGNITION_REQUEST;
import static pl.es8it.mas.contract.vehicle.VehicleTopics.IGNITION_RESPONSE;

public class VehicleRabbitMqAdapter implements VehiclePort {

    private static final String VEHICLE_NOT_CONNECTED = "No connection to the vehicle";
    private static final String VEHICLE_SOFTWARE_ERROR = "Vehicle software error";
    private static final String VEHICLE_NOT_RESPONDING = "Vehicle is not responding";
    private final RabbitTemplate rabbitTemplate;
    private final AmqpAdmin amqpAdmin;
    private final JsonMapper jsonMapper;
    private final Validator validator;
    private final Duration responseTimeout;

    public VehicleRabbitMqAdapter(RabbitTemplate rabbitTemplate, AmqpAdmin amqpAdmin, JsonMapper jsonMapper,
                                  Validator validator, Duration responseTimeout) {
        this.rabbitTemplate = rabbitTemplate;
        this.amqpAdmin = amqpAdmin;
        this.jsonMapper = jsonMapper;
        this.validator = validator;
        this.responseTimeout = responseTimeout;
    }

    @Override
    public Ignition getIgnitionStatus() {
        var queue = amqpAdmin.declareQueue();
        try {
            var exchange = new TopicExchange(EXCHANGE);
            amqpAdmin.declareBinding(BindingBuilder.bind(queue).to(exchange).with(IGNITION_RESPONSE));
            amqpAdmin.declareBinding(BindingBuilder.bind(queue).to(exchange).with(IGNITION_ERROR));
            requestIgnition();
            return toIgnition(receiveIgnition(queue.getName()));
        } finally {
            amqpAdmin.deleteQueue(queue.getName());
        }
    }

    private void requestIgnition() {
        var correlation = new CorrelationData();
        rabbitTemplate.send(EXCHANGE, IGNITION_REQUEST, MessageBuilder.withBody(new byte[0]).build(), correlation);
        try {
            correlation.getFuture().get(responseTimeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MasInternalServerException();
        } catch (ExecutionException | TimeoutException e) {
            throw new MasInternalServerException();
        }
        if (correlation.getReturned() != null) {
            throw new MasServiceUnavailableException(VEHICLE_NOT_CONNECTED);
        }
    }

    private Message receiveIgnition(String queueName) {
        var response = rabbitTemplate.receive(queueName, responseTimeout.toMillis());
        if (response == null) {
            throw new MasServiceTimeoutException(VEHICLE_NOT_RESPONDING);
        }
        return response;
    }

    private Ignition toIgnition(Message response) {
        if (!IGNITION_RESPONSE.equals(response.getMessageProperties().getReceivedRoutingKey())) {
            throw new MasInternalServerException(VEHICLE_SOFTWARE_ERROR);
        }
        var ignition = readIgnition(response.getBody());
        if (!validator.validate(ignition).isEmpty()) {
            throw new MasInternalServerException(VEHICLE_SOFTWARE_ERROR);
        }
        return new Ignition(IgnitionStatus.valueOf(ignition.getStatus().name()));
    }

    private VehicleIgnitionResponseDTO readIgnition(byte[] body) {
        try {
            return jsonMapper.readValue(body, VehicleIgnitionResponseDTO.class);
        } catch (JacksonException e) {
            throw new MasInternalServerException(VEHICLE_SOFTWARE_ERROR);
        }
    }
}
