package tn.iset.smartrecruit.offers.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import tn.iset.smartrecruit.offers.dto.SkillCount;
import tn.iset.smartrecruit.offers.OffersServiceApplication;
import tn.iset.smartrecruit.offers.service.OffreEmploiService;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OffrePublicController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = OffersServiceApplication.class)
class OffrePublicControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private OffreEmploiService service;

    @Test
    void returnsPublishedSkillsAsJson() throws Exception {
        when(service.publishedSkillStats("java", 5))
                .thenReturn(List.of(new SkillCount("java", 3)));

        mvc.perform(get("/api/offres/competences")
                        .queryParam("q", "java")
                        .queryParam("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(content().json("[\"java\"]"));

        verify(service).publishedSkillStats("java", 5);
    }
}
