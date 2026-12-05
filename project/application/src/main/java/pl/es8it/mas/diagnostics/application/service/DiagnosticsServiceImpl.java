package pl.es8it.mas.diagnostics.application.service;

import pl.es8it.mas.diagnostics.application.data.IgnitionOutput;
import pl.es8it.mas.diagnostics.application.port.in.DiagnosticsService;
import pl.es8it.mas.diagnostics.application.port.out.VehiclePort;

public class DiagnosticsServiceImpl implements DiagnosticsService {

    private final VehiclePort vehiclePort;

    public DiagnosticsServiceImpl(VehiclePort vehiclePort) {
        this.vehiclePort = vehiclePort;
    }

    @Override
    public IgnitionOutput getIgnitionStatus() {
        return new IgnitionOutput(vehiclePort.getIgnitionStatus().status());
    }
}
