package pl.es8it.mas.diagnostics.application.port.out;

import pl.es8it.mas.diagnostics.domain.model.Ignition;

public interface VehiclePort {

    Ignition getIgnitionStatus();
}
