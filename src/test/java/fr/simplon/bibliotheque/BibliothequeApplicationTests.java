package fr.simplon.bibliotheque;

import fr.simplon.bibliotheque.controller.AuthController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class BibliothequeApplicationTests {

	@Autowired
	private AuthController authController;

	@Autowired
	private MockMvc mvc;

	@Test
	void contextLoads() {
		assertThat(this.authController).isNotNull();
	}

	@Test
	@WithMockUser(authorities = { "SCOPE_ROLE_USER "})
	public void shouldGetBooks() throws Exception {
		this.mvc.perform(get("/api/books"))
				.andDo(print())
				.andExpect(status().isOk());
	}

}
