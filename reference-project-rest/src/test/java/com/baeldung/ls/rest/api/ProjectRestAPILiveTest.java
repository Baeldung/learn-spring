package com.baeldung.ls.rest.api;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import com.baeldung.ls.web.dto.ProjectDto;

@SpringBootTest
public class ProjectRestAPILiveTest {

    private static final String BASE_URL = "http://localhost:8080/projects";

    private RestClient restClient = RestClient.create();

    @Test
    public void givenProjectExists_whenGet_thenSuccess() {
        ResponseEntity<ProjectDto> response = restClient.get()
            .uri(BASE_URL + "/1")
            .retrieve()
            .toEntity(ProjectDto.class);

        assertSame(response.getStatusCode(), HttpStatus.OK);
        assertNotNull(response.getBody());
    }

    @Test
    public void givenNewProject_whenCreated_thenSuccess() {
        ProjectDto newProject = new ProjectDto(1L, "First Project", LocalDate.now());
        ResponseEntity<Void> response = restClient.post()
            .uri(BASE_URL)
            .body(newProject)
            .retrieve()
            .toBodilessEntity();

        assertSame(response.getStatusCode(), HttpStatus.CREATED);
    }

}
