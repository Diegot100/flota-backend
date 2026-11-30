package cl.transportesrapido.flota;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

class SeguridadIntegrationTest extends IntegrationTestBase {

    private String refreshJson(String refreshToken) {
        return "{\"refreshToken\":\"" + refreshToken + "\"}";
    }

    @Test
    void rechazaPeticionesSinToken() throws Exception {
        mvc.perform(get("/api/viajes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rechazaUnTokenInvalido() throws Exception {
        mvc.perform(get("/api/viajes").header(HttpHeaders.AUTHORIZATION, "Bearer esto.no.es.un.jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rechazaCredencialesIncorrectas() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elLoginEntregaTokensYLosDatosDelUsuario() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"marcela\",\"password\":\"" + PASSWORD_DEMO + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.usuario.rol").value("CONDUCTOR"))
                .andExpect(jsonPath("$.usuario.conductorId").value(2));
    }

    @Test
    void meDevuelveElUsuarioAutenticado() throws Exception {
        mvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, bearer("jefe")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("jefe"))
                .andExpect(jsonPath("$.rol").value("JEFE"));
    }

    @Test
    void unClienteNoPuedeAsignarViajes() throws Exception {
        mvc.perform(patch("/api/viajes/4/asignar")
                        .header(HttpHeaders.AUTHORIZATION, bearer("andes"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patente\":\"EF9012\",\"conductorId\":2}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unConductorNoPuedeAccederAFlotaNiAClientes() throws Exception {
        String hector = bearer("hector");
        mvc.perform(get("/api/vehiculos").header(HttpHeaders.AUTHORIZATION, hector))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/clientes").header(HttpHeaders.AUTHORIZATION, hector))
                .andExpect(status().isForbidden());
    }

    @Test
    void mantenimientoNoPuedeVerViajes() throws Exception {
        mvc.perform(get("/api/viajes").header(HttpHeaders.AUTHORIZATION, bearer("mantencion")))
                .andExpect(status().isForbidden());
    }

    @Test
    void unClienteSoloVeSusPropiosViajes() throws Exception {
        mvc.perform(get("/api/viajes").header(HttpHeaders.AUTHORIZATION, bearer("andes")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.clienteId != 1)]").isEmpty());
    }

    @Test
    void unClienteNoPuedeLeerElViajeDeOtroCliente() throws Exception {
        mvc.perform(get("/api/viajes/2").header(HttpHeaders.AUTHORIZATION, bearer("andes")))
                .andExpect(status().isForbidden());
    }

    @Test
    void unConductorSoloVeSusPropiosViajes() throws Exception {
        mvc.perform(get("/api/viajes").header(HttpHeaders.AUTHORIZATION, bearer("ivan")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.conductorId != 3)]").isEmpty());
    }

    @Test
    void unConductorNoPuedeAvanzarElViajeDeOtroConductor() throws Exception {
        mvc.perform(patch("/api/viajes/2/avanzar")
                        .header(HttpHeaders.AUTHORIZATION, bearer("marcela"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"ENTREGADO\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void elRefreshTokenSeRotaYElAnteriorQuedaInvalido() throws Exception {
        String respuesta = login("supervisor").getResponse().getContentAsString();
        String refresh = JsonPath.read(respuesta, "$.refreshToken");

        MvcResult renovado = mvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshJson(refresh)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        String refreshNuevo = JsonPath.read(renovado.getResponse().getContentAsString(), "$.refreshToken");

        mvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshJson(refresh)))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshJson(refreshNuevo)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cerrarSesionRevocaElRefreshToken() throws Exception {
        String respuesta = login("jefe").getResponse().getContentAsString();
        String refresh = JsonPath.read(respuesta, "$.refreshToken");

        mvc.perform(post("/api/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshJson(refresh)))
                .andExpect(status().isNoContent());

        mvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshJson(refresh)))
                .andExpect(status().isUnauthorized());
    }
}
