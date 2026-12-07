package vn.edu.securitydemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * 11 test bảo mật: mỗi test = 1 tình huống (expected result ghi rõ trong tên và assert).
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityAuthorizationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ---------- Authentication ----------

    @Test
    void loginWithCorrectPasswordSucceeds() throws Exception {
        mockMvc.perform(formLogin().user("admin").password("Admin@123"))
                .andExpect(authenticated().withUsername("admin"));
    }

    @Test
    void loginWithWrongPasswordIsRejected() throws Exception {
        mockMvc.perform(formLogin().user("admin").password("sai-mat-khau"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void passwordIsHashedWithBcrypt() {
        String hash = passwordEncoder.encode("Admin@123");
        assertFalse(hash.contains("Admin@123"), "Hash không được chứa plaintext");
        assertTrue(hash.startsWith("$2"), "BCrypt hash bắt đầu bằng $2");
        assertTrue(passwordEncoder.matches("Admin@123", hash));
    }

    // ---------- Authorization theo URL ----------

    @Test
    void redirectsAnonymousUserToLoginWhenOpeningAdminPage() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void returnsForbiddenForUserOpeningAdminPage() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void allowsAdminToOpenAdminPage() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin"));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void allowsUserToOpenMemberPage() throws Exception {
        mockMvc.perform(get("/user/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("user"));
    }

    // ---------- Authorization theo HTTP method + CSRF ----------

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void userCanViewBooksWithGet() throws Exception {
        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(view().name("books"));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void userCannotDeleteBookEvenWithValidCsrfToken() throws Exception {
        mockMvc.perform(post("/books/1/delete").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanDeleteBookWithCsrfToken() throws Exception {
        mockMvc.perform(post("/books/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminPostWithoutCsrfTokenIsForbidden() throws Exception {
        mockMvc.perform(post("/books/1/delete"))
                .andExpect(status().isForbidden());
    }
}
