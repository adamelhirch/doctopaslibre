package fr.doctopaslibre.service;

import java.util.Map;

public interface SanteService {

    /** Etat de l'API et de la connexion a la base. */
    Map<String, Object> etat();
}
