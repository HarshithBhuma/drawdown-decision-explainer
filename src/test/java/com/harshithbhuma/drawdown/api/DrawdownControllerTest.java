package com.harshithbhuma.drawdown.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DrawdownControllerTest {

    @Autowired MockMvc mvc;

    @Test void evaluatesStpEligibleRequest() throws Exception {
        mvc.perform(post("/api/drawdowns/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"facilityId":"FAC-001","borrowerStatus":"ACTIVE",
                                 "facilityLimit":5000000,"currentUtilized":1200000,
                                 "requestedAmount":500000}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value("STP_ELIGIBLE"));
    }
}
