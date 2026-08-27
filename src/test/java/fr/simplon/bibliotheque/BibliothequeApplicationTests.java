package fr.simplon.bibliotheque;

import fr.simplon.bibliotheque.controller.AuthController;
import fr.simplon.bibliotheque.controller.BookController;
import fr.simplon.bibliotheque.entity.Book;
import fr.simplon.bibliotheque.entity.User;
import fr.simplon.bibliotheque.repository.BookRepository;
import fr.simplon.bibliotheque.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BibliothequeApplicationTests {

	@Autowired
	private AuthController authController;

	@Autowired
	private BookController bookController;

	@Autowired
	private BookRepository bookRepository;
	@Autowired
	private UserRepository userRepository;
	private UUID bookId;

	@Autowired
	private MockMvc mvc;

	@BeforeEach
	void setUp() {
		Book book = new Book();
		book.setTitre("Fauves");
		book.setAuteur("Mélissa Da Costa");
		book.setCategorie("Animal");
		book.setAnneePublication(2026);
		book.setNbExemplaire(3);
		bookId = bookRepository.save(book).getId();
	}

	@AfterEach
	void setDown() {
		bookRepository.deleteAll();
	}

	@Test
	void contextLoads() {
		assertThat(this.authController).isNotNull();
	}

	// Utilisateur USER peut consulter les livres
	@Test
	@WithMockUser(authorities = { "ROLE_USER" })
	public void shouldAllowAuthenticatedUserToAccessBooks() throws Exception {
		this.mvc.perform(get("/api/books"))
				.andDo(print())
				.andExpect(status().isOk());
	}

	// Utilisateur USER ne peut pas supprimer un livre
	@Test
	@WithMockUser(authorities = { "ROLE_USER" })
	public void shouldNotAllowAuthenticatedUserToDeleteBooks() throws Exception {
		this.mvc.perform(delete("/api/books/{id}", bookId))
				.andDo(print())
				.andExpect(status().isForbidden());
	}

	// Utilisateur ADMIN peut créer un livre
	@Test
	@WithMockUser(authorities = { "ROLE_ADMIN" })
	public void shouldAllowAuthenticatedAdminToCreateBooks() throws Exception {
		String newBook = """
            {
              "titre" : "Carrie",
              "auteur" : "Stephen King",
              "categorie" : "Broché",
              "anneePublication" : 1974,
              "nbExemplaire" : 5
            }
            """;

		this.mvc.perform(post("/api/books")
				.contentType(MediaType.APPLICATION_JSON)
				.content(newBook))
				.andDo(print())
				.andExpect(status().isCreated());
	}

	// Utilisateur ADMIN peut modifier un livre
	@Test
	@WithMockUser(authorities = { "ROLE_ADMIN" })
	public void shouldAllowAuthenticatedAdminToModifyBooks() throws Exception {

		String bookToModify = """
				{
				  "titre" : "Fauves",
				  "auteur" : "Mélissa Da Costa",
				  "categorie" : "Broché",
				  "anneePublication" : 2026,
				  "nbExemplaire" : 5
				}
				""";

		this.mvc.perform(put("/api/books/{id}", bookId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(bookToModify))
				.andDo(print())
				.andExpect(status().isOk());
	}

	// Utilisateur ADMIN peut supprimer un livre
	@Test
	@WithMockUser(authorities = { "ROLE_ADMIN" })
	public void shouldAllowAuthenticatedAdminToDeleteBooks() throws Exception {
		this.mvc.perform(delete("/api/books/{id}", bookId))
				.andDo(print())
				.andExpect(status().isOk());
	}

	// POST /api/auth/register
	// — le code HTTP retourné
	// — la création de l'utilisateur
	// — que le mot de passe n'est pas enregistré en clair.
	@Test
	public void shouldAllowUserToRegister() throws Exception {
		String rawPassword = "securepassword";

		String newUser = """
				{
				  "username" : "newUser",
				  "email" : "user@test.fr",
				  "password" : "%s"
				}
				""".formatted(rawPassword);

		this.mvc.perform(post("/api/auth/register")
					.contentType(MediaType.APPLICATION_JSON)
					.content(newUser))
				.andDo(print())
				.andExpect(status().isCreated());

		User savedUser = userRepository.findByUsername("newUser").orElseThrow();

		assertThat(savedUser.getPassword()).isNotEqualTo(rawPassword);
	}

	// POST /api/auth/login :
	// — identifiants valides : un JWT est retourné
	@Test
	public void shoudlReturnTokenJWT() throws Exception {

		String newUser = """
				{
				  "username" : "newUser",
				  "password" : "securepassword"
				}
				""";

		this.mvc.perform(post("/api/auth/login")
					.contentType(MediaType.APPLICATION_JSON)
					.content(newUser))
				.andDo(print())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").exists())
				.andExpect(jsonPath("$.token").isNotEmpty());
	}

	// POST /api/auth/login :
	// — identifiants invalides : la connexion est refusée
	@Test
	public void shouldNotReturnTokenJwt() throws Exception {

		String newUser = """
				{
				  "username" : "un_utilisateur_lambda",
				  "password" : "securepassword"
				}
				""";

		this.mvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(newUser))
				.andDo(print())
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.token").doesNotExist());
	}
}
