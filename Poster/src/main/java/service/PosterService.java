package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.bson.types.ObjectId;
import com.mongodb.ConnectionString;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import static com.mongodb.client.model.Filters.eq;
import donnees.Poster;

public class PosterService {

    private MongoCollection<Document> postersCollection;
    private MongoClient mongoClient;

    public PosterService() {
        this.connexionMongo();
    }

    private void connexionMongo() {
        // À remplacer par votre adresse MongoDB
        ConnectionString connectionString = new ConnectionString("mongodb://localhost:27017");
        mongoClient = MongoClients.create(connectionString);
        MongoDatabase database = mongoClient.getDatabase("posters_db");
        postersCollection = database.getCollection("posters");
    }

    // Récupérer un poster par ID
    public Poster findById(String idPoster) {
        Document doc = postersCollection.find(eq("_id", new ObjectId(idPoster))).first();
        return doc != null ? documentToPoster(doc) : null;
    }

    // Récupérer tous les posters d'un film spécifique
    public List<Poster> findByMovieId(String movieId) {
        List<Poster> posters = new ArrayList<>();
        for (Document doc : postersCollection.find(eq("filmId", movieId))) {
            posters.add(documentToPoster(doc));
        }
        return posters;
    }

    // Créer un poster
    public void create(Poster poster) {
        if (poster.getIdPoster() == null || poster.getIdPoster().isEmpty()) {
            throw new IllegalArgumentException("L'ID est requis");
        }
        Document doc = posterToDocument(poster);
        postersCollection.insertOne(doc);
    }

    // Mettre à jour un poster
    public boolean update(String idPoster, Poster poster) {
        Document doc = posterToDocument(poster);
        var result = postersCollection.replaceOne(eq("_id", new ObjectId(idPoster)), doc);
        return result.getModifiedCount() > 0;
    }

    // Supprimer un poster
    public boolean delete(String idPoster) {
        var result = postersCollection.deleteOne(eq("_id", new ObjectId(idPoster)));
        return result.getDeletedCount() > 0;
    }

    // Convertir Document MongoDB en Poster
    private Poster documentToPoster(Document doc) {
        return new Poster(
            doc.getObjectId("_id").toString(),
            doc.getString("titre"),
            doc.getString("description"),
            LocalDate.parse(doc.getString("dateCreation")),
            doc.getString("filmId")
        );
    }

    // Convertir Poster en Document MongoDB
    private Document posterToDocument(Poster poster) {
        return new Document()
            .append("titre", poster.getTitre())
            .append("description", poster.getDescription())
            .append("dateCreation", poster.getDatePublication().toString())
            .append("filmId", poster.getFilmId());
    }

    // Fermer la connexion
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }
}