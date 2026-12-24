package ma.uca.mlia.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class EtudiantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EtudiantRepository repository;

    @BeforeEach
    void vider() {
        repository.findAll().forEach(e -> repository.delete(e.id()));
    }

    private Long creer(String nom) throws Exception {
        String body = "{\"nom\":\"" + nom + "\",\"email\":\"a@uca.ac.ma\",\"age\":20}";
        String json = mockMvc.perform(post("/api/etudiants")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Long.valueOf(JsonPath.read(json, "$.id").toString());
    }

    @Test
    void creationRetourne201EtLocation() throws Exception {
        mockMvc.perform(post("/api/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Amina\",\"email\":\"amina@uca.ac.ma\",\"age\":21}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nom").value("Amina"));
    }

    @Test
    void lectureParId() throws Exception {
        Long id = creer("Youssef");
        mockMvc.perform(get("/api/etudiants/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Youssef"));
    }

    @Test
    void idInconnuRetourne404Json() throws Exception {
        mockMvc.perform(get("/api/etudiants/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void validationRejetteLesDonneesInvalides() throws Exception {
        mockMvc.perform(post("/api/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"email\":\"pas-un-email\",\"age\":10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechercheParParametreDeRequete() throws Exception {
        creer("Amina Zahra");
        creer("Youssef");
        mockMvc.perform(get("/api/etudiants/recherche").param("nom", "amina"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void modificationEtSuppression() throws Exception {
        Long id = creer("Karim");
        mockMvc.perform(put("/api/etudiants/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Karim B\",\"email\":\"k@uca.ac.ma\",\"age\":22}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Karim B"));

        mockMvc.perform(delete("/api/etudiants/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/etudiants/" + id)).andExpect(status().isNotFound());
    }
}
