package edu.sst.peertutoringexchange;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PeerTutoringExchangeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sampleWalkthroughCreateSearchAndLookupByOwner() throws Exception {
        // Create Asha Rao
        String profilePayload = """
                {
                  "name": "Asha Rao",
                  "email": "asha@example.test",
                  "bio": "Teaches Java to beginners",
                  "tags": ["java"]
                }
                """;

        MvcResult profileResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profilePayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.bio").value("Teaches Java to beginners"))
                .andExpect(jsonPath("$.tags", hasSize(1)))
                .andExpect(jsonPath("$.tags[0]").value("java"))
                .andReturn();

        Number profileId = JsonPath.read(profileResult.getResponse().getContentAsString(), "$.id");

        // Create Java collections practice under Asha Rao
        String offerPayload = """
                {
                  "title": "Java collections practice",
                  "description": "Beginner exercises on lists and maps",
                  "tags": ["collections"],
                  "ownerId": %d
                }
                """.formatted(profileId.longValue());

        MvcResult offerResult = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(offerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Java collections practice"))
                .andExpect(jsonPath("$.description").value("Beginner exercises on lists and maps"))
                .andExpect(jsonPath("$.tags[0]").value("collections"))
                .andExpect(jsonPath("$.ownerId").value(profileId.longValue()))
                .andExpect(jsonPath("$.ownerName").value("Asha Rao"))
                .andReturn();

        Number offerId = JsonPath.read(offerResult.getResponse().getContentAsString(), "$.id");

        // Find each record by tag (mixed-case)
        mockMvc.perform(get("/api/profiles/search").param("tag", "JaVa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(profileId.longValue()));

        mockMvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(offerId.longValue()));

        // Retrieve listing through its owner
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId.longValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(offerId.longValue()))
                .andExpect(jsonPath("$[0].title").value("Java collections practice"));
    }

    @Test
    void profileCrudReplacePatchAndErrors() throws Exception {
        String createPayload = """
                {
                  "name": "Ravi Kumar",
                  "email": "ravi@example.test",
                  "bio": "Algorithms mentor",
                  "tags": ["dsa", "java", "DSA"]
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tags", containsInAnyOrder("dsa", "java", "DSA")))
                .andReturn();

        long id = ((Number) JsonPath.read(createResult.getResponse().getContentAsString(), "$.id")).longValue();

        // Duplicate email (case-insensitive) -> 409 Conflict
        String duplicateEmailPayload = """
                {
                  "name": "Other User",
                  "email": "RAVI@EXAMPLE.TEST",
                  "bio": "Duplicate",
                  "tags": ["python"]
                }
                """;
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateEmailPayload))
                .andExpect(status().isConflict());

        // List all & get by ID
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/profiles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ravi Kumar"));

        // PUT replace full state (preserves ID)
        String replacePayload = """
                {
                  "name": "Ravi K.",
                  "email": "ravi.k@example.test",
                  "bio": "Updated bio",
                  "tags": ["spring", "jpa"]
                }
                """;
        mockMvc.perform(put("/api/profiles/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(replacePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Ravi K."))
                .andExpect(jsonPath("$.email").value("ravi.k@example.test"))
                .andExpect(jsonPath("$.bio").value("Updated bio"))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("spring", "jpa")));

        // PATCH one field + explicit null preserves other fields
        String patchPayload = """
                {
                  "bio": "Patched bio only",
                  "name": null,
                  "email": null,
                  "tags": null
                }
                """;
        mockMvc.perform(patch("/api/profiles/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Ravi K."))
                .andExpect(jsonPath("$.email").value("ravi.k@example.test"))
                .andExpect(jsonPath("$.bio").value("Patched bio only"))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("spring", "jpa")));

        // Search with no match -> 200 empty array
        mockMvc.perform(get("/api/profiles/search").param("tag", "rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Invalid input -> 400 Bad Request
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "not-an-email",
                                  "bio": "Bio",
                                  "tags": []
                                }
                                """))
                .andExpect(status().isBadRequest());

        // Blank search tag -> 400 Bad Request
        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest());

        // Missing profile -> 404 Not Found
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void offerCrudReplacePatchAndOwnerErrors() throws Exception {
        // Create owner
        MvcResult profileResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Meera Nair",
                                  "email": "meera@example.test",
                                  "bio": "Backend tutor",
                                  "tags": ["spring"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        long ownerId = ((Number) JsonPath.read(profileResult.getResponse().getContentAsString(), "$.id")).longValue();

        // Create offer for missing owner -> 404
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Orphan Offer",
                                  "description": "Should fail",
                                  "tags": ["java"],
                                  "ownerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        // Create valid offer
        MvcResult offerResult = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Spring Boot Basics",
                                  "description": "Beginner REST APIs",
                                  "tags": ["spring", "rest"],
                                  "ownerId": %d
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isCreated())
                .andReturn();

        long offerId = ((Number) JsonPath.read(offerResult.getResponse().getContentAsString(), "$.id")).longValue();

        // List all & get by ID
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/listings/{id}", offerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring Boot Basics"));

        // PUT replace
        mockMvc.perform(put("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Spring Boot Intermediate",
                                  "description": "Intermediate JPA and testing",
                                  "tags": ["spring", "jpa"],
                                  "ownerId": %d
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offerId))
                .andExpect(jsonPath("$.title").value("Spring Boot Intermediate"))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("spring", "jpa")));

        // PATCH title only with explicit null for other fields
        mockMvc.perform(patch("/api/listings/{id}", offerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Spring Boot & JPA",
                                  "description": null,
                                  "tags": null,
                                  "ownerId": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(offerId))
                .andExpect(jsonPath("$.title").value("Spring Boot & JPA"))
                .andExpect(jsonPath("$.description").value("Intermediate JPA and testing"))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("spring", "jpa")));

        // Unknown owner lookup -> 404
        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound());

        // Missing offer -> 404
        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound());
    }
}
