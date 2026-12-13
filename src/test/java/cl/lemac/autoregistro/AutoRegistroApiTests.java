package cl.lemac.autoregistro;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class AutoRegistroApiTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void healthEndpointRespondeOkYAvisoNoClinico() throws Exception {
        mvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("OK"))
                .andExpect(jsonPath("$.aviso").exists());
    }

    @Test
    void catalogoEndpointRetornaFormatoCompatibleConAndroid() throws Exception {
        mvc.perform(get("/api/catalogos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value("2026.12"))
                .andExpect(jsonPath("$.catalogos").isArray())
                .andExpect(jsonPath("$.catalogos[0].ambito").exists())
                .andExpect(jsonPath("$.catalogos[0].opciones").isArray());
    }

    @Test
    void flujoLoginYRegistroCriticoActivaAvisoDeApoyo() throws Exception {
        String loginJson = "{\"email\":\"demo@lemac.test\",\"password\":\"Demo1234!\"}";
        String resp = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String token = resp.split("\"token\":\"")[1].split("\"")[0];

        String registroCritico = "{\"fechaDia\":\"2026-12-09\",\"ambito\":\"ADICCIONES\",\"nivel\":4,\"opcion\":\"Estrés\",\"accion\":\"Respiración consciente\",\"estadoObjetivo\":\"PARCIAL\",\"notas\":\"Prueba crítica\"}";

        mvc.perform(post("/api/registros")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroCritico))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.avisoApoyo.requiereApoyo").value(true))
                .andExpect(jsonPath("$.avisoApoyo.lineasAyuda[0]").value("*4141 (Prevención del Suicidio)"));
    }
}
