package fr.doctopaslibre.controller;

import fr.doctopaslibre.service.SanteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** GET /api/sante : prouve que l'API tourne et que la base repond. */
@RestController
@RequestMapping("/api/sante")
public class SanteController {

    private final SanteService santeService;

    public SanteController(SanteService santeService) {
        this.santeService = santeService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> sante() {
        Map<String, Object> etat = santeService.etat();
        HttpStatus code = "OK".equals(etat.get("baseDeDonnees")) ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(code).body(etat);
    }
}
