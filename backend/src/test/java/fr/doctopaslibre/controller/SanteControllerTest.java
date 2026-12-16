package fr.doctopaslibre.controller;

import fr.doctopaslibre.service.SanteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SanteController.class)
@TestPropertySource(properties = "app.cors.origines=http://localhost:5173")
class SanteControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SanteService santeService;

    @Test
    void renvoie200QuandLaBaseRepond() throws Exception {
        when(santeService.etat()).thenReturn(Map.of("api", "OK", "baseDeDonnees", "OK"));
        mvc.perform(get("/api/sante"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseDeDonnees").value("OK"));
    }

    @Test
    void renvoie503QuandLaBaseNeRepondPas() throws Exception {
        when(santeService.etat()).thenReturn(Map.of("api", "OK", "baseDeDonnees", "KO"));
        mvc.perform(get("/api/sante")).andExpect(status().isServiceUnavailable());
    }
}
