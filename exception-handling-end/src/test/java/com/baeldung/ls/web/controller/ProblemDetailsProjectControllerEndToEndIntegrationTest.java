package com.baeldung.ls.web.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.baeldung.alternativecontextconfig.web.errors.ProblemDetailsGlobalExceptionHandler;
import com.baeldung.ls.LsApp;
import com.baeldung.ls.persistence.model.Project;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ContextConfiguration(classes = { LsApp.class, ProblemDetailsGlobalExceptionHandler.class })
public class ProblemDetailsProjectControllerEndToEndIntegrationTest {

    @Autowired
    RestTestClient restTestClient;

    @Test
    public void givenDefaultProjectsPersisted_whenRequestAllProjects_thenRetrieveListWithEntities() throws Exception {
        this.restTestClient.get()
            .uri("/projects")
            .exchange()
            .expectStatus()
            .isOk()
            .expectBody(Project[].class)
            .value(projects -> assertThat(projects).hasSizeGreaterThanOrEqualTo(2));
    }

    @Test
    public void whenCreateUsingXmlContentType_thenHandledResponseRetrieved() throws Exception {
        this.restTestClient.post()
            .uri("/projects")
            .contentType(MediaType.APPLICATION_XML)
            .exchange()
            .expectStatus()
            .isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
            .expectBody(String.class)
            .value(body -> assertThat(body).startsWith("Media Type not supported: "));
    }

    @Test
    public void whenGetNonExistingProject_thenGetEntityRetrieves4xxWithBootErrorFields() throws Exception {
        this.restTestClient.get()
            .uri("/projects/99")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNotFound()
            .expectBody(ProblemDetail.class)
            .value(problem -> assertThat(problem.getDetail()).isEqualTo("Project not found"));
    }

    @Test
    public void whenDeleteNonExistingProject_thenGetEntityRetrieves4xx() throws Exception {
        this.restTestClient.delete()
            .uri("/projects/99")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNotFound()
            .expectBody(String.class)
            .isEqualTo("Exception retrieving data: No class com.baeldung.ls.persistence.model.Project entity with id 99 exists");
    }

}
