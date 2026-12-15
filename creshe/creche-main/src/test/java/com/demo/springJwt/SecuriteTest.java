package com.demo.springJwt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.demo.springJwt.repository.MessageContactRepository;

@SpringBootTest
@AutoConfigureMockMvc
class SecuriteTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    MessageContactRepository messages;

    private static final String INFOS = "{\"nom\":\"Les Petits Pas\"}";

    @Test
    void public_peutLireLeSite() throws Exception {
        for (String url : new String[] {"/site/infos", "/site/sections", "/site/programme", "/site/equipe"}) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    void visiteur_nePeutPasModifier() throws Exception {
        mvc.perform(put("/site/infos").contentType(MediaType.APPLICATION_JSON).content(INFOS))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void visiteur_nePeutPasLireLesDemandes() throws Exception {
        mvc.perform(get("/preins/Allpreins")).andExpect(status().isUnauthorized());
        mvc.perform(get("/contact")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = "EDUCATEUR")
    void educateur_nePeutPasModifierLeSite() throws Exception {
        mvc.perform(put("/site/infos").contentType(MediaType.APPLICATION_JSON).content(INFOS))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void admin_peutModifierLeSite() throws Exception {
        mvc.perform(put("/site/infos").contentType(MediaType.APPLICATION_JSON).content(INFOS))
                .andExpect(status().isOk());
    }

    @Test
    void contact_enregistreMessage() throws Exception {
        long avant = messages.count();
        mvc.perform(post("/contact").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Lina\",\"email\":\"lina@exemple.dz\",\"message\":\"Bonjour\"}"))
                .andExpect(status().isCreated());
        org.assertj.core.api.Assertions.assertThat(messages.count()).isEqualTo(avant + 1);
    }

    @Test
    void contact_champPiege_nEnregistreRien() throws Exception {
        long avant = messages.count();
        mvc.perform(post("/contact").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Bot\",\"email\":\"b@b.b\",\"message\":\"spam\",\"siteWeb\":\"x\"}"))
                .andExpect(status().isCreated());
        org.assertj.core.api.Assertions.assertThat(messages.count()).isEqualTo(avant);
    }

    @Test
    void contact_messageVide_400() throws Exception {
        mvc.perform(post("/contact").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Lina\",\"email\":\"lina@exemple.dz\",\"message\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void preinscription_publique_201() throws Exception {
        mvc.perform(post("/preins/add").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Adam\",\"lastName\":\"Benali\",\"birth\":\"2024-03-01\","
                                + "\"firstNameP\":\"Lina\",\"lastNameP\":\"Benali\",\"email\":\"lina@exemple.dz\","
                                + "\"telephone\":\"0550123456\"}"))
                .andExpect(status().isCreated());
    }
}
