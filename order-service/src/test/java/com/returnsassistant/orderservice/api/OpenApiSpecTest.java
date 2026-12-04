package com.returnsassistant.orderservice.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.returnsassistant.orderservice.TestcontainersConfiguration;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Keeps docs/order-service-openapi.json in sync with the code.
 * Fails if the API changed but the committed spec wasn't updated.
 * To update the spec: ./mvnw test -Dtest=OpenApiSpecTest -Dopenapi.update=true
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev") // API docs and Swagger UI are only on in the dev profile
class OpenApiSpecTest {

    private static final Path SPEC_FILE = Path.of("..", "docs", "order-service-openapi.json");

    private final JsonMapper json = JsonMapper.builder().build();

    @Autowired
    MockMvc mvc;

    @Test
    void committedSpecMatchesGeneratedSpec() throws Exception {
        String body = mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        ObjectNode generated = (ObjectNode) json.readTree(body);
        generated.remove("servers"); // depends on where the app runs

        if (Boolean.getBoolean("openapi.update")) {
            Files.writeString(SPEC_FILE, json.writerWithDefaultPrettyPrinter().writeValueAsString(generated) + "\n");
        }

        assertThat(SPEC_FILE)
                .as("Missing %s. Run: ./mvnw test -Dtest=OpenApiSpecTest -Dopenapi.update=true", SPEC_FILE)
                .exists();
        JsonNode committed = json.readTree(Files.readString(SPEC_FILE));
        assertThat(generated)
                .as("API changed. Run: ./mvnw test -Dtest=OpenApiSpecTest -Dopenapi.update=true, then commit the spec")
                .isEqualTo(committed);
    }

    @Test
    void specDocumentsBothOrderEndpoints() throws Exception {
        String body = mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode paths = json.readTree(body).get("paths");

        assertThat(paths.has("/api/v1/orders/{orderNumber}")).isTrue();
        assertThat(paths.has("/api/v1/orders")).isTrue();
    }

    @Test
    void swaggerUiIsAvailableInDevProfile() throws Exception {
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
