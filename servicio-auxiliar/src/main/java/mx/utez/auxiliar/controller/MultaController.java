package mx.utez.auxiliar.controller;

import mx.utez.auxiliar.dto.MultaResponse;
import mx.utez.auxiliar.service.MultaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class MultaController {

    private final MultaService multaService;

    public MultaController(MultaService multaService) {
        this.multaService = multaService;
    }

    // GET /api/multa?seccion=Infantil&diasAtraso=3
    @GetMapping("/multa")
    public ResponseEntity<MultaResponse> calcularMulta(
            @RequestParam String seccion,
            @RequestParam int diasAtraso) {
        return ResponseEntity.ok(multaService.calcular(seccion, diasAtraso));
    }

    // GET /api/tarifas -> tabla de tarifas por seccion
    @GetMapping("/tarifas")
    public ResponseEntity<Map<String, Integer>> tarifas() {
        return ResponseEntity.ok(multaService.obtenerTarifas());
    }
}
