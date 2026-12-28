package pl.es8it.mas.diagnostics.infrastructure.adapter.messaging.rabbitmq;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import pl.es8it.mas.contract.vehicle.dto.IgnitionStatusDTO;
import pl.es8it.mas.contract.vehicle.dto.VehicleIgnitionResponseDTO;
import pl.es8it.mas.core.infrastructure.web.rest.error.MasInternalServerException;
import pl.es8it.mas.core.infrastructure.web.rest.error.MasServiceTimeoutException;
import pl.es8it.mas.core.infrastructure.web.rest.error.MasServiceUnavailableException;
import pl.es8it.mas.diagnostics.domain.model.Ignition;
import pl.es8it.mas.diagnostics.domain.model.IgnitionStatus;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static pl.es8it.mas.contract.vehicle.VehicleTopics.EXCHANGE;
import static pl.es8it.mas.contract.vehicle.VehicleTopics.IGNITION_ERROR;
import static pl.es8it.mas.contract.vehicle.VehicleTopics.IGNITION_REQUEST;
import static pl.es8it.mas.contract.vehicle.VehicleTopics.IGNITION_RESPONSE;

@ExtendWith(MockitoExtension.class)
class VehicleRabbitMqAdapterTest {

    private static final String QUEUE = "ignition-response";
    private static final byte[] BODY = new byte[0];
    private static final Duration RESPONSE_TIMEOUT = Duration.ofMillis(1234);

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private AmqpAdmin amqpAdmin;

    @Mock
    private JsonMapper jsonMapper;

    @Mock
    private Validator validator;

    @Mock
    private ConstraintViolation<VehicleIgnitionResponseDTO> violation;

    private VehicleRabbitMqAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new VehicleRabbitMqAdapter(rabbitTemplate, amqpAdmin, jsonMapper, validator, RESPONSE_TIMEOUT);
        given(amqpAdmin.declareQueue()).willReturn(new Queue(QUEUE));
    }

    @ParameterizedTest
    @EnumSource(IgnitionStatusDTO.class)
    void shouldReturnIgnitionStatusReportedByVehicle(IgnitionStatusDTO status) {
        givenRequestSent(true);
        givenResponse(IGNITION_RESPONSE);
        var dto = new VehicleIgnitionResponseDTO();
        dto.setStatus(status);
        given(jsonMapper.readValue(BODY, VehicleIgnitionResponseDTO.class)).willReturn(dto);

        var ignition = adapter.getIgnitionStatus();

        assertEquals(new Ignition(IgnitionStatus.valueOf(status.name())), ignition);
        then(amqpAdmin).should().deleteQueue(QUEUE);
    }

    @Test
    void shouldListenForResponseAndErrorOfVehicle() {
        givenRequestSent(true);

        assertThrows(MasServiceTimeoutException.class, adapter::getIgnitionStatus);

        var bindings = ArgumentCaptor.forClass(Binding.class);
        then(amqpAdmin).should(times(2)).declareBinding(bindings.capture());
        assertEquals(List.of(IGNITION_RESPONSE, IGNITION_ERROR), bindings.getAllValues().stream().map(Binding::getRoutingKey).toList());
    }

    @Test
    void shouldFailWhenVehicleIsNotConnected() {
        givenRequestSent(false);

        var thrown = assertThrows(MasServiceUnavailableException.class, adapter::getIgnitionStatus);

        assertEquals("No connection to the vehicle", thrown.getErrorMessage());
    }

    @Test
    void shouldFailWhenVehicleReportsInternalError() {
        givenRequestSent(true);
        givenResponse(IGNITION_ERROR);

        var thrown = assertThrows(MasInternalServerException.class, adapter::getIgnitionStatus);

        assertEquals("Vehicle software error", thrown.getErrorMessage());
    }

    @Test
    void shouldFailWhenVehicleTakesTooLongToRespond() {
        givenRequestSent(true);

        var thrown = assertThrows(MasServiceTimeoutException.class, adapter::getIgnitionStatus);

        assertEquals("Vehicle is not responding", thrown.getErrorMessage());
        then(rabbitTemplate).should().receive(QUEUE, RESPONSE_TIMEOUT.toMillis());
    }

    @Test
    void shouldFailWhenVehicleReportsInvalidData() {
        givenRequestSent(true);
        givenResponse(IGNITION_RESPONSE);
        var dto = new VehicleIgnitionResponseDTO();
        given(jsonMapper.readValue(BODY, VehicleIgnitionResponseDTO.class)).willReturn(dto);
        given(validator.validate(dto)).willReturn(Set.of(violation));

        var thrown = assertThrows(MasInternalServerException.class, adapter::getIgnitionStatus);

        assertEquals("Vehicle software error", thrown.getErrorMessage());
    }

    private void givenRequestSent(boolean connected) {
        willAnswer(invocation -> {
            CorrelationData correlation = invocation.getArgument(3);
            if (!connected) {
                correlation.setReturned(mock(ReturnedMessage.class));
            }
            correlation.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).given(rabbitTemplate).send(eq(EXCHANGE), eq(IGNITION_REQUEST), any(), any());
    }

    private void givenResponse(String channel) {
        given(rabbitTemplate.receive(eq(QUEUE), anyLong()))
                .willReturn(MessageBuilder.withBody(BODY).setReceivedRoutingKey(channel).build());
    }
}
