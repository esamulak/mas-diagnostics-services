package pl.es8it.mas.diagnostics.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.es8it.mas.diagnostics.application.port.in.DiagnosticsService;
import pl.es8it.mas.diagnostics.application.port.out.VehiclePort;
import pl.es8it.mas.diagnostics.application.service.DiagnosticsServiceImpl;

@Configuration
public class DiagnosticsConfiguration {

    @Bean
    public DiagnosticsService diagnosticsService(VehiclePort vehiclePort) {
        return new DiagnosticsServiceImpl(vehiclePort);
    }
}
