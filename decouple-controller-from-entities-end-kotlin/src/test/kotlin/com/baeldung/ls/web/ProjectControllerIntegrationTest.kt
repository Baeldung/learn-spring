package com.baeldung.ls.web

import com.baeldung.ls.web.JsonWriter.asJsonString
import org.hamcrest.Matchers
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import tools.jackson.databind.cfg.DateTimeFeature
import tools.jackson.module.kotlin.jacksonMapperBuilder
import java.text.SimpleDateFormat
import java.time.LocalDate

@SpringBootTest
@AutoConfigureMockMvc
class ProjectControllerIntegrationTest(@Autowired val mvc: MockMvc) {

    @Test
    fun `When application starts Then default projects should be persisted`() {
        (1..3).forEach {
            mvc.get("/projects/$it").andExpect {
                status { isOk() }
                jsonPath("$.id") { Matchers.`is`(it) }
                jsonPath("$.name") { Matchers.`is`("Project $it") }
            }
        }
    }

    @Test
    fun `When creating new project Then new project should be saved in database`() {
        mvc.get("/projects/4").andExpect {
            status { isNotFound() }
        }

        val newProject = ProjectDto(null, "new project", LocalDate.now())
        mvc.post("/projects") {
            contentType = MediaType.APPLICATION_JSON
            content = asJsonString(newProject)
        }.andExpect {
            status { isOk() }
        }.andReturn()

        mvc.get("/projects/4").andExpect {
            status { isOk() }
            jsonPath("$.id") { Matchers.`is`(4) }
            jsonPath("$.name") { Matchers.`is`("new project") }
        }
    }
}

object JsonWriter {
    private val mapper = jacksonMapperBuilder()
        .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
        .defaultDateFormat(SimpleDateFormat("dd-MM-yyyy"))
        .build()

    fun asJsonString(obj: Any): String =
        mapper.writerFor(ProjectDto::class.java).writeValueAsString(obj)
}