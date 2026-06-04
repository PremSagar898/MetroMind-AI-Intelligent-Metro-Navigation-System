package com.metromind;

import com.metromind.model.MetroLine;
import com.metromind.model.Station;
import com.metromind.service.StationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
class StationControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean  StationService stationService;

    Station makeStation() {
        MetroLine line = MetroLine.builder().id(1).name("Red Line").colorCode("#E53935").isActive(true).build();
        return Station.builder().id(1).name("Miyapur").code("MYP")
                .line(line).latitude(17.49).longitude(78.35)
                .isInterchange(false).isActive(true).delayMinutes(0).build();
    }

    @Test
    void getAll_returnsStations() throws Exception {
        when(stationService.getAllStations()).thenReturn(List.of(makeStation()));

        mockMvc.perform(get("/api/stations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].name").value("Miyapur"))
                .andExpect(jsonPath("$.data[0].code").value("MYP"));
    }

    @Test
    void search_returnsResults() throws Exception {
        when(stationService.search("miyapur")).thenReturn(List.of(makeStation()));

        mockMvc.perform(get("/api/stations/search?q=miyapur"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("Miyapur"));
    }

    @Test
    void getById_found() throws Exception {
        when(stationService.getById(1)).thenReturn(makeStation());

        mockMvc.perform(get("/api/stations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));
    }
}
