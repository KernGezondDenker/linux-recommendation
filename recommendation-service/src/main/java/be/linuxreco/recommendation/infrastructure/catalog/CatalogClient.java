package be.linuxreco.recommendation.infrastructure.catalog;

import be.linuxreco.recommendation.domain.DistributionCandidate;
import be.linuxreco.recommendation.domain.UserProfile;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

// le client http vers catalog-service.
//
// c'est ici que se materialise la decomposition en micro-services :
// recommendation-service n'a AUCUNE connexion a la base. il demande les
// donnees a l'autre service, par le reseau.
//
// cout assume de ce choix : un appel reseau la ou un appel de methode
// suffirait, donc de la latence et une panne possible entre les deux.
// benefice : les deux services peuvent tourner sur deux machines
// distinctes (ce que les consignes demandent), et toute la persistance
// reste concentree dans un seul des deux
@Component
public class CatalogClient {

    private final RestClient restClient;

    // @Value lit une propriete de application.yml, qui elle-meme lit une
    // variable d'environnement. en local ca pointe vers localhost, dans
    // docker-compose vers le nom du conteneur
    // le builder est FOURNI par spring au lieu d'etre fabrique ici : c'est
    // ce qui permet a un test de brancher un faux catalog dessus (#106)
    public CatalogClient(@Value("${catalog.base-url}") String baseUrl, RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }

    // la forme json qu'on recoit de catalog-service.
    //
    // declaree ici, dans le fichier qui parle a l'autre service : si le
    // catalogue change sa reponse, c'est ce seul fichier qu'on adapte.
    // l'algorithme, lui, ne bouge pas
    private record CatalogDistribution(
            Long id,
            String name,
            Integer minRamMb,
            Integer recommendedRamMb,
            Integer minStorageGb,
            Integer minCpuMhz,
            Integer minCpuCores,
            int difficultyLevel,
            boolean shipsProprietaryDrivers,
            boolean supports32bit,
            // Boolean et pas boolean : un catalogue plus ancien que la #174
            // n'envoie pas la cle. absente = "pas legere", comme le
            // DEFAULT FALSE de la colonne (V6)
            Boolean isLightweight,
            Map<String, Integer> useCaseWeights
    ) {
        // la traduction vers le modele du moteur
        DistributionCandidate toDomain() {
            return new DistributionCandidate(
                    id, name, minRamMb, recommendedRamMb, minStorageGb,
                    minCpuMhz, minCpuCores, difficultyLevel,
                    shipsProprietaryDrivers, supports32bit,
                    Boolean.TRUE.equals(isLightweight),
                    // si le champ manque dans le json, on met une map vide
                    // plutot que de laisser passer un null
                    useCaseWeights == null ? Map.of() : useCaseWeights);
        }
    }

    public List<DistributionCandidate> fetchAll() {

        // appel http get, puis conversion automatique du json en tableau
        // d'objets java
        CatalogDistribution[] body = restClient.get()
                .uri("/api/v1/distributions")
                .retrieve()
                .body(CatalogDistribution[].class);

        // le corps peut etre null si la reponse est vide : on renvoie une
        // liste vide plutot que de laisser exploser l'appelant
        if (body == null) {
            return List.of();
        }

        return List.of(body).stream().map(CatalogDistribution::toDomain).toList();
    }

    // la forme json de POST /api/v1/sessions (#130). les champs sont
    // recopies un par un : une donnee ajoutee plus tard a UserProfile ne
    // partira pas dans l'historique sans qu'on l'ait decide (RG-05)
    private record CatalogSession(Answers answers, Long recommendedDistributionId) {

        private record Answers(
                int ramMb,
                int storageGb,
                int cpuMhz,
                int cpuCores,
                boolean is32bitOnly,
                boolean hasProprietaryGpu,
                int skillLevel,
                Set<String> selectedUseCases,
                boolean prefersLightweight
        ) {
        }

        static CatalogSession from(UserProfile p, Long recommendedDistributionId) {
            return new CatalogSession(
                    new Answers(p.ramMb(), p.storageGb(), p.cpuMhz(), p.cpuCores(),
                            p.is32bitOnly(), p.hasProprietaryGpu(), p.skillLevel(),
                            p.selectedUseCases(), p.prefersLightweight()),
                    recommendedDistributionId);
        }
    }

    // enregistre une recommandation. leve une exception si catalog-service
    // refuse ou ne repond pas : c'est SessionRecorder qui decide de la
    // tolerer
    public void saveSession(UserProfile profile, Long recommendedDistributionId) {
        restClient.post()
                .uri("/api/v1/sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(CatalogSession.from(profile, recommendedDistributionId))
                .retrieve()
                .toBodilessEntity();
    }
}
