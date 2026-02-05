package com.example.LabAPI;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfiguration
public class SecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void shouldReturn401WhenAccessingProtectedResourceWithoutToken() throws Exception {
        mockMvc.perform(get("/api/tracks"))
               .andExpect(status().isUnauthorized()); 
    }
}