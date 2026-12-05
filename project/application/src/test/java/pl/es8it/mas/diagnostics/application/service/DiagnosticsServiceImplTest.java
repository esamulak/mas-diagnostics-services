package pl.es8it.mas.diagnostics.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.es8it.mas.diagnostics.application.data.IgnitionOutput;
import pl.es8it.mas.diagnostics.application.port.out.VehiclePort;
import pl.es8it.mas.diagnostics.domain.model.Ignition;
import pl.es8it.mas.diagnostics.domain.model.IgnitionStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class DiagnosticsServiceImplTest {

    @Mock
    private VehiclePort vehiclePort;

    @InjectMocks
    private DiagnosticsServiceImpl diagnosticsService;

    @ParameterizedTest
    @EnumSource(IgnitionStatus.class)
    void shouldReturnIgnitionStatusReportedByVehicle(IgnitionStatus status) {
        given(vehiclePort.getIgnitionStatus()).willReturn(new Ignition(status));

        var output = diagnosticsService.getIgnitionStatus();

        assertEquals(new IgnitionOutput(status), output);
    }

    @Test
    void shouldPropagateVehicleError() {
        var vehicleError = new RuntimeException();
        given(vehiclePort.getIgnitionStatus()).willThrow(vehicleError);

        var thrown = assertThrows(RuntimeException.class, diagnosticsService::getIgnitionStatus);

        assertSame(vehicleError, thrown);
    }
}
