package lt.techin.recipes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration test: the whole application (security, controllers, services, H2 database)
 * is started and called through HTTP like a real client.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {"app.admin.email=admin@test.lt", "app.admin.password=admin-password-1"})
class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void fullRecipeFlowWithPermissions() throws Exception {
        String admin = login("admin@test.lt", "admin-password-1");
        String alice = registerAndLogin("Alice");
        String bob = registerAndLogin("Bob");

        // ADMIN creates a category; a USER may not
        String categoryBody = "{\"name\":\"Soups " + UUID.randomUUID() + "\"}";
        assertEquals(403, send(HttpMethod.POST, "/api/categories", categoryBody, bob).getStatus());
        MockHttpServletResponse category = send(HttpMethod.POST, "/api/categories", categoryBody, admin);
        assertEquals(201, category.getStatus());
        long categoryId = read(category).path("id").asLong();

        // Creating a recipe needs a token
        String recipeBody = "{\"title\":\"Tomato soup\",\"description\":\"Cook it.\",\"categoryId\":" + categoryId + "}";
        assertEquals(401, send(HttpMethod.POST, "/api/recipes", recipeBody, null).getStatus());

        // Validation: missing required fields → 400
        assertEquals(400, send(HttpMethod.POST, "/api/recipes", "{\"title\":\"\"}", alice).getStatus());

        // Alice creates a recipe
        MockHttpServletResponse created = send(HttpMethod.POST, "/api/recipes", recipeBody, alice);
        assertEquals(201, created.getStatus());
        long recipeId = read(created).path("id").asLong();

        // Anyone can read the public list (a page)
        MockHttpServletResponse list = send(HttpMethod.GET, "/api/recipes?q=tomato&sort=title,asc", null, null);
        assertEquals(200, list.getStatus());
        assertTrue(read(list).path("totalElements").asLong() >= 1);

        // Bob may not edit or delete Alice's recipe
        assertEquals(403, send(HttpMethod.PUT, "/api/recipes/" + recipeId, recipeBody, bob).getStatus());
        assertEquals(403, send(HttpMethod.DELETE, "/api/recipes/" + recipeId, null, bob).getStatus());

        // A category that still has recipes cannot be deleted
        assertEquals(409, send(HttpMethod.DELETE, "/api/categories/" + categoryId, null, admin).getStatus());

        // Alice deletes her own recipe; then the category can be deleted
        assertEquals(204, send(HttpMethod.DELETE, "/api/recipes/" + recipeId, null, alice).getStatus());
        assertEquals(204, send(HttpMethod.DELETE, "/api/categories/" + categoryId, null, admin).getStatus());

        // Users list is ADMIN only
        assertEquals(403, send(HttpMethod.GET, "/api/admin/users", null, alice).getStatus());
        assertEquals(200, send(HttpMethod.GET, "/api/admin/users", null, admin).getStatus());
    }

    // ---- helpers ----

    private String registerAndLogin(String name) throws Exception {
        String email = name.toLowerCase() + "-" + UUID.randomUUID() + "@test.lt";
        String body = "{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"password\":\"long-password-1\"}";
        assertEquals(201, send(HttpMethod.POST, "/api/auth/register", body, null).getStatus());
        return login(email, "long-password-1");
    }

    private String login(String email, String password) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        MockHttpServletResponse response = send(HttpMethod.POST, "/api/auth/login", body, null);
        assertEquals(200, response.getStatus());
        return read(response).path("accessToken").asString();
    }

    private MockHttpServletResponse send(HttpMethod method, String path, String body, String token) throws Exception {
        MockHttpServletRequestBuilder request = request(method, path);
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(body);
        }
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return mvc.perform(request).andReturn().getResponse();
    }

    private JsonNode read(MockHttpServletResponse response) throws Exception {
        return json.readTree(response.getContentAsString());
    }
}
