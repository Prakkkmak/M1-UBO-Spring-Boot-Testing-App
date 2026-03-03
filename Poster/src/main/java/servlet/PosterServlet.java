package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;

import com.google.gson.Gson; // Pour convertir en JSON

import donnees.Poster;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.PosterService;

// @WebServlet = Décoration qui enregistre cette classe comme servlet web
// urlPatterns = Chemin d'accès : http://localhost:8080/poster/api/posters
@WebServlet(name = "PosterServlet", urlPatterns = { "/api/posters" })
public class PosterServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// Service pour accéder à MongoDB
	private PosterService posterService;

	// Initialisation du servlet au démarrage
	@Override
	public void init() throws ServletException {
		super.init();
		// On crée une instance du service MongoDB
		this.posterService = new PosterService();
	}

	// ⭐ Traite les requêtes GET 
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// Configure la réponse en JSON
		response.setContentType("application/json; charset=UTF-8");

		// CORS = Permet au frontend d'accéder à cette API
		response.addHeader("Access-Control-Allow-Origin", "*"); // Autorise toutes les origines
		response.addHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
		response.addHeader("Access-Control-Allow-Headers", "Content-Type");

		String operation = request.getParameter("operation"); // Récupère le paramètre "operation"
		String json = "";
		Gson gson = new Gson(); // Convertisseur Object → JSON

		try {
			// OPÉRATION 1 : Rechercher un poster par ID
			if ("findById".equals(operation)) {
				String idPoster = request.getParameter("id");
				Poster poster = posterService.findById(idPoster);
				json = gson.toJson(poster); // Convertit l'objet Poster en JSON
				// Exemple de réponse : {"idPoster":"123","titre":"Avengers",...}
			}

			// OPÉRATION 2 : Récupérer tous les posters d'un film
			else if ("findByMovieId".equals(operation)) {
				String movieId = request.getParameter("movieId");
				List<Poster> posters = posterService.findByMovieId(movieId);
				json = gson.toJson(posters); // Convertit la liste en JSON
				// Exemple : [{"idPoster":"123",...},{"idPoster":"124",...}]
			}
		} catch (Exception e) {
			// En cas d'erreur, retourne une réponse d'erreur
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR); // 500
			json = gson.toJson(new ErrorResponse("Erreur: " + e.getMessage()));
		}

		// Écrit la réponse JSON dans la réponse HTTP
		PrintWriter out = response.getWriter();
		out.write(json);
		out.close();
	}

	// ⭐ Traite les requêtes POST 
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.setContentType("application/json; charset=UTF-8");
		response.addHeader("Access-Control-Allow-Origin", "*");

		try {
			// Récupère les paramètres du formulaire POST
			String title = request.getParameter("titre");
			String description = request.getParameter("description");
			String filmId = request.getParameter("filmId");

			// Crée un nouvel objet Poster
			Poster poster = new Poster(null, // L'ID sera généré par MongoDB
					title, description, LocalDate.now(), // Date actuelle
					filmId);

			// Sauvegarde dans MongoDB
			posterService.create(poster);

			// Retourne une réponse de succès
			response.setStatus(HttpServletResponse.SC_CREATED); // Code 201
			PrintWriter out = response.getWriter();
			out.write(new Gson().toJson(new SuccessResponse("Poster créé avec succès")));
			out.close();
		} catch (Exception e) {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR); // 500
		}
	}

	// Appelé quand le serveur arrête le servlet
	@Override
	public void destroy() {
		super.destroy();
		// Ferme la connexion MongoDB pour libérer les ressources
		posterService.close();
	}

	// Classes utilitaires pour les messages d'erreur/succès
	private static class ErrorResponse {
		String error;

		ErrorResponse(String error) {
			this.error = error;
		}
	}

	private static class SuccessResponse {
		String message;

		SuccessResponse(String message) {
			this.message = message;
		}
	}
}