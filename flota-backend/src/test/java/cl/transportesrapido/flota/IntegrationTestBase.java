package cl.transportesrapido.flota;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
abstract class IntegrationTestBase {

    protected static final String PASSWORD_DEMO = "Flota2026!";

    @Autowired
    protected MockMvc mvc;

    protected MvcResult login(String username) throws Exception {
        return mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + PASSWORD_DEMO + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
    }

    protected String token(String username) throws Exception {
        return JsonPath.read(login(username).getResponse().getContentAsString(), "$.accessToken");
    }

    protected String bearer(String username) throws Exception {
        return "Bearer " + token(username);
    }
}
