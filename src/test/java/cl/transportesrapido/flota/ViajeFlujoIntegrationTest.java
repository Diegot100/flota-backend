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

class ViajeFlujoIntegrationTest extends IntegrationTestBase {

    private static final String VIAJE_VALIDO = """
            {"clienteId":1,"origen":"Santiago","destino":"Curicó","servicio":"TR002","carga":"Abarrotes","kmEstimado":100}
            """;

    private int crearViajeComoCliente() throws Exception {
        MvcResult res = mvc.perform(post("/api/viajes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("andes"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VIAJE_VALIDO))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(res.getResponse().getContentAsString(), "$.id");
    }

    @Test
    void flujoCompletoDeUnViajeConUnUsuarioPorRol() throws Exception {
        MvcResult res = mvc.perform(post("/api/viajes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("andes"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VIAJE_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("SOLICITADO"))
                .andExpect(jsonPath("$.clienteId").value(1))
                .andExpect(jsonPath("$.costo").value(230000))
                .andReturn();
        int id = JsonPath.read(res.getResponse().getContentAsString(), "$.id");

        mvc.perform(patch("/api/viajes/" + id + "/asignar")
                        .header(HttpHeaders.AUTHORIZATION, bearer("supervisor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patente\":\"EF9012\",\"conductorId\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ASIGNADO"))
                .andExpect(jsonPath("$.patente").value("EF9012"));

        String marcela = bearer("marcela");
        mvc.perform(patch("/api/viajes/" + id + "/avanzar")
                        .header(HttpHeaders.AUTHORIZATION, marcela)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"EN_TRANSITO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_TRANSITO"));

        mvc.perform(patch("/api/viajes/" + id + "/avanzar")
                        .header(HttpHeaders.AUTHORIZATION, marcela)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"ENTREGADO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENTREGADO"));

        String admin = bearer("admin");
        mvc.perform(get("/api/vehiculos/EF9012").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DISPONIBLE"))
                .andExpect(jsonPath("$.km").value(95100));

        mvc.perform(get("/api/conductores/2").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DISPONIBLE"))
                .andExpect(jsonPath("$.viajesCompletados").value(10));
    }

    @Test
    void noPermiteAsignarUnVehiculoQueEstaEnViaje() throws Exception {
        int id = crearViajeComoCliente();
        mvc.perform(patch("/api/viajes/" + id + "/asignar")
                        .header(HttpHeaders.AUTHORIZATION, bearer("supervisor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"patente\":\"AB1234\",\"conductorId\":2}"))
                .andExpect(status().isConflict());
    }

    @Test
    void noPermiteSaltarseEstadosDelViaje() throws Exception {
        int id = crearViajeComoCliente();
        mvc.perform(patch("/api/viajes/" + id + "/avanzar")
                        .header(HttpHeaders.AUTHORIZATION, bearer("supervisor"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"ENTREGADO\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void rechazaUnViajeConDatosInvalidos() throws Exception {
        String invalido = "{\"clienteId\":1,\"origen\":\"\",\"destino\":\"Curicó\",\"servicio\":\"TR002\",\"carga\":\"Abarrotes\",\"kmEstimado\":-5}";
        mvc.perform(post("/api/viajes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("andes"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalido))
                .andExpect(status().isBadRequest());
    }

    @Test
    void respondeNoEncontradoParaUnViajeInexistente() throws Exception {
        mvc.perform(get("/api/viajes/99999").header(HttpHeaders.AUTHORIZATION, bearer("admin")))
                .andExpect(status().isNotFound());
    }
}
