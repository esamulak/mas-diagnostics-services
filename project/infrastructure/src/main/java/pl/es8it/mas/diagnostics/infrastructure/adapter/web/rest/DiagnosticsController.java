package pl.es8it.mas.diagnostics.infrastructure.adapter.web.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import pl.es8it.mas.contract.diagnostics.DiagnosticsApi;
import pl.es8it.mas.contract.diagnostics.dto.IgnitionResponseDTO;
import pl.es8it.mas.contract.diagnostics.dto.IgnitionStatusDTO;
import pl.es8it.mas.diagnostics.application.port.in.DiagnosticsService;

@RestController
public class DiagnosticsController implements DiagnosticsApi {

    private final DiagnosticsService diagnosticsService;

    public DiagnosticsController(DiagnosticsService diagnosticsService) {
        this.diagnosticsService = diagnosticsService;
    }

    @Override
    public ResponseEntity<IgnitionResponseDTO> getIgnitionStatus() {
        var ignition = diagnosticsService.getIgnitionStatus();
        return ResponseEntity.ok(new IgnitionResponseDTO(IgnitionStatusDTO.valueOf(ignition.status().name())));
    }
}
