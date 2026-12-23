package be.linuxreco.recommendation.infrastructure.rest;

import be.linuxreco.recommendation.domain.ScoringEngine;
import be.linuxreco.recommendation.domain.UserProfile;
import be.linuxreco.recommendation.infrastructure.catalog.CatalogClient;
import be.linuxreco.recommendation.infrastructure.catalog.SessionRecorder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Set;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// la porte http du moteur.
//
// le controleur ne contient AUCUN calcul : il recupere le catalogue,
// delegue a ScoringEngine, confie la trace a SessionRecorder, traduit le
// resultat. l'algorithme reste du java pur, testable sans serveur.
//
// ce service est SANS ETAT : rien n'est conserve entre deux requetes,
// chaque appel porte toutes les donnees necessaires. du coup on peut en
// lancer plusieurs exemplaires, et le redemarrer sans rien perdre
@RestController
@RequestMapping("/api/v1/recommendations")
public class RecommendationController {

    private final CatalogClient catalogClient;
    private final SessionRecorder sessionRecorder;

    public RecommendationController(CatalogClient catalogClient, SessionRecorder sessionRecorder) {
        this.catalogClient = catalogClient;
        this.sessionRecorder = sessionRecorder;
    }

    // POST et pas GET : la requete porte un corps (le profil complet), et
    // GET n'est pas fait pour ca
    @PostMapping
    // @Valid declenche la validation des annotations ci-dessous. si la
    // requete est mal formee, spring renvoie une erreur 400 AVANT que le
    // moteur ne soit appele : le code metier n'a pas a se defendre contre
    // des valeurs absurdes venues du reseau
    public RecommendationResponse recommend(@Valid @RequestBody Request request) {

        var candidates = catalogClient.fetchAll();
        var profile = request.toDomain();

        var outcome = ScoringEngine.recommend(candidates, profile);

        // l'historique ne retient que la premiere du classement (F7).
        // l'envoi se fait en arriere-plan et n'echoue jamais ici
        sessionRecorder.record(profile, firstId(outcome));

        return new RecommendationResponse(
            outcome.fallbackApplied(),
            outcome.results().stream()
                .map(s -> Item.from(s, profile))
                .toList());
    }

    // null si le classement est vide, donc si le catalogue l'est aussi
    private static Long firstId(ScoringEngine.Recommendation outcome) {
        return outcome.results().isEmpty()
                ? null
                : outcome.results().getFirst().distribution().id();
    }

    // le corps de la requete. declare ici plutot que dans son propre
    // fichier : il n'existe que pour cette route.
    //
    // les bornes ne sont pas decoratives, c'est une mesure de securite
    // elementaire : toute entree utilisateur est par principe non fiable
    public record Request(
            @Min(128) @Max(1048576) int ramMb,
            @Min(1)   @Max(1048576) int storageGb,
            @Min(1)   @Max(100000)  int cpuMhz,
            @Min(1)   @Max(256)     int cpuCores,
            boolean is32bitOnly,
            boolean hasProprietaryGpu,
            @Min(1) @Max(5) int skillLevel,
            // bornes larges (#146) : cinq cas d'usage existent aujourd'hui, et
            // use_case.code est un VARCHAR(30). sans elles, une liste de
            // plus d'un million de codes etait acceptee. @NotNull vise un
            // ELEMENT null, que Set.copyOf refuserait plus loin par un 500 ;
            // la liste elle-meme reste facultative (voir toDomain)
            @Size(max = 50) Set<@NotNull @Size(max = 30) String> selectedUseCases,
            // facultatif (us #170, critere 3) : Boolean pour distinguer
            // "absent" de "false", puis absent -> false. un appel qui
            // ignore ce champ obtient exactement le classement d'avant
            Boolean prefersLightweight
    ) {
        UserProfile toDomain() {
            return new UserProfile(ramMb, storageGb, cpuMhz, cpuCores,
                    is32bitOnly, hasProprietaryGpu, skillLevel,
                    selectedUseCases == null ? Set.of() : selectedUseCases,
                    Boolean.TRUE.equals(prefersLightweight));
        }
    }

    // une distribution dans la reponse. on ne publie pas l'objet complet du
    // moteur : le score brut et toute la distribution n'interessent pas le
    // front
    public record Item(Long distributionId, String name, int score, List<String> reasons) {

        static Item from(ScoringEngine.Scored s, UserProfile profile) {
            return new Item(
                    s.distribution().id(),
                    s.distribution().name(),
                    s.finalScore(),
                    ReasonFormatter.toTexts(s.reasons(), profile.selectedUseCases(),
                            s.distribution().useCaseWeights()));
        }
    }

    // l'enveloppe renvoyee au navigateur. fallbackApplied dit si le repli
    // RG-01 a ete applique : le front doit alors afficher un avertissement
    public record RecommendationResponse(boolean fallbackApplied, List<Item> results) {
    }
}
