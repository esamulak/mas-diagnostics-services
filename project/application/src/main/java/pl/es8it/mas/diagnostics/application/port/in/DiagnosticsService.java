package pl.es8it.mas.diagnostics.application.port.in;

import pl.es8it.mas.diagnostics.application.data.IgnitionOutput;

public interface DiagnosticsService {

    IgnitionOutput getIgnitionStatus();
}
