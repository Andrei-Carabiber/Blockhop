package ch.usi.inf.bsc.sa4.blockhop.controller;


import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.RestTestClient;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LevelController.class)
@AutoConfigureRestTestClient
@DisplayName("The level controller")
@Import(SecurityConfiguration.class)
public class LevelControllerTest {

    @MockitoBean
    private LevelService levelService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName( "POST /levels should create a level with 200 OK")
    @WithMockUser(username = "User1")
    public void testPostCreateLevel() throws Exception {
        CreateLevelDto dto = new CreateLevelDto("Level1", "User1", "", new WorldLayer(), new ObjectLayer(), new ClearConditionDto("NONE", 0));

        when(levelService.createLevel(any(), any(), any(), any(), any(), any()))
                .thenReturn(new Level("Level1", "User1", "", new WorldLayer(), new ObjectLayer(), new ClearCondition()));

        mockMvc.perform(post("/levels")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().is(201));
    }

}
