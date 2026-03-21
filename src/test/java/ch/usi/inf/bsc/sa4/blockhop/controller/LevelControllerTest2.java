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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(LevelController.class)
@DisplayName("The level controller")
@AutoConfigureRestTestClient
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
public class LevelControllerTest2 {

    @MockitoBean
    private LevelService levelService;

    @Autowired
    private RestTestClient restTestClient;

    @Test
    @DisplayName("POST /levels should create a level with 200 OK")
    @AutoConfigureRestTestClient
    @WithMockUser(username = "User1")
    public void testPostCreateLevel() {
        CreateLevelDto dto = new CreateLevelDto("Level1", "User1", "", new WorldLayer(), new ObjectLayer(), new ClearConditionDto("NONE", 0));

        // This is probably a little broad :)
        when(levelService.createLevel(any(), any(), any(), any(), any(), any())).thenReturn(new Level("Level1", "User1", "", new WorldLayer(), new ObjectLayer(), new ClearCondition()));

        restTestClient.post().uri("/levels").body(dto).exchange().expectStatus().isCreated();
        restTestClient.post().uri("/levels").body(dto).exchange().expectBody(CreateLevelDto.class).isEqualTo(dto);

    }

}
