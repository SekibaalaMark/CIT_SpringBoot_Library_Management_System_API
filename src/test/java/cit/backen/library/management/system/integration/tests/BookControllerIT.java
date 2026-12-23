package cit.backen.library.management.system.integration.tests;



import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class BookControllerIT {

    @Container
    @ServiceConnection(name = "redis")
    static GenericContainer<?> redis = new GenericContainer<>("redis:7")
            .withExposedPorts(6379);

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    MockMvc mockMvc;

        @Test
        void librarianCanAddABook() throws Exception {
            mockMvc.perform(post("/api/v1/books")
                            .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_LIBRARIAN")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(""" 
                        {"isbn": "AX9034","edition":"FIRST","status":"AVAILABLE","title": "Things Fall Apart", "author": "Chinua Achebe"} 
                        """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status").value("SUCCESS"))
                    .andExpect(jsonPath("$.data.title").value("Things Fall Apart"));
        }

    @Test
    void librarianCannotAddBookWithBlankTitle() throws Exception{
        mockMvc.perform(post("/api/v1/books")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_LIBRARIAN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"isbn": "AX9034","edition":"FIRST","status":"AVAILABLE","author": "Chinua Achebe"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"));
    }

    @Test
    void librarianCannotAddBookWithBlankIsbn() throws Exception{
        mockMvc.perform(post("/api/v1/books")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_LIBRARIAN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"edition":"FIRST","status":"AVAILABLE","title": "Things Fall Apart", "author": "Chinua Achebe"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"));
    }


    @Test
    void librarianCannotAddBookWithBlankEdition() throws Exception{
        mockMvc.perform(post("/api/v1/books")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_LIBRARIAN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"isbn": "AX9034","status":"AVAILABLE","title": "Things Fall Apart", "author": "Chinua Achebe"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"));
    }

    @Test
    void librarianCannotAddBookWithBlankAuthor() throws Exception{
        mockMvc.perform(post("/api/v1/books")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_LIBRARIAN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"isbn": "AX9034","edition":"FIRST","status":"AVAILABLE","title": "Things Fall Apart"} 
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"));
    }


    @Test
    void librarianCannotAddBookWithBlankStatus() throws Exception{
        mockMvc.perform(post("/api/v1/books")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_LIBRARIAN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"isbn": "AX9034","edition":"FIRST","title": "Things Fall Apart", "author": "Chinua Achebe"} 
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"));
    }

    @Test
    void UnAuthorizedUserCannotAddABook() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""" 
                    {"isbn": "AX9034","edition":"FIRST","status":"AVAILABLE","title": "Things Fall Apart", "author": "Chinua Achebe"} 
                    """))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void MemberCannotAddABook() throws Exception {
        mockMvc.perform(post("/api/v1/books")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MEMBER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""" 
                        {"isbn": "AX9034","edition":"FIRST","status":"AVAILABLE","title": "Things Fall Apart", "author": "Chinua Achebe"} 
                        """))
                .andExpect(status().isForbidden());
    }


    @Test
    void librarianCannotFindAThatDoesNotExistBook() throws Exception {
        mockMvc.perform(get("/api/v1/books/id/999")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_LIBRARIAN"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"));
    }


}
