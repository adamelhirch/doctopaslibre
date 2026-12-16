package fr.doctopaslibre.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class SanteServiceImpl implements SanteService {

    private final JdbcTemplate jdbc;

    public SanteServiceImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<String, Object> etat() {
        Map<String, Object> etat = new LinkedHashMap<>();
        etat.put("api", "OK");
        try {
            etat.put("baseDeDonnees", "OK");
            etat.put("version", jdbc.queryForObject("select version()", String.class));
        } catch (Exception e) {
            etat.put("baseDeDonnees", "KO");
            etat.put("erreur", e.getMessage());
        }
        return etat;
    }
}
