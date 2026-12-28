package be.linuxreco.catalog.infrastructure.persistence.mongo;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

// charge les donnees de reference dans mongodb, a chaque demarrage.
//
// l'equivalent mongo de V2__seed_reference_data.sql : flyway remplit
// mysql, cette classe remplit mongo. la SOURCE DE VERITE reste les
// migrations sql. le fichier json reproduit leur etat final (V2 a V13,
// sauf install_method, que seule la base mysql contient)
// et doit etre mis a jour a chaque nouvelle migration de donnees.
// DonneesDeReferenceConcordanceTest verifie que les deux concordent.
//
// strategie : saveAll avec des identifiants fixes. spring data fait un
// REMPLACEMENT quand le document existe deja, une insertion sinon. le
// chargement est donc idempotent : relancer le service ne cree aucun
// doublon, et une valeur corrigee dans le json est appliquee au
// prochain demarrage.
//
// limite assumee : un element RETIRE du json resterait dans mongo. le
// catalogue ne fait que grandir, et une suppression se ferait a la main.
// vider les collections a chaque demarrage l'eviterait, mais laisserait
// l'api repondre une liste vide pendant le chargement.
@Component
@Profile("mongo")
public class ChargeurDonneesReference implements ApplicationRunner {

    private static final String FICHIER = "mongo/donnees-de-reference.json";

    // la forme du fichier json : trois listes, dont les noms doivent
    // correspondre exactement aux cles du fichier
    record DonneesDeReference(
            List<UseCaseDocument> useCases,
            List<DistributionDocument> distributions,
            List<ApplicationDocument> applications) {
    }

    private final SpringDataMongoUseCaseRepository useCases;
    private final SpringDataMongoDistributionRepository distributions;
    private final SpringDataMongoApplicationRepository applications;

    public ChargeurDonneesReference(SpringDataMongoUseCaseRepository useCases,
                                    SpringDataMongoDistributionRepository distributions,
                                    SpringDataMongoApplicationRepository applications) {
        this.useCases = useCases;
        this.distributions = distributions;
        this.applications = applications;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        DonneesDeReference donnees = lire();

        useCases.saveAll(donnees.useCases());
        distributions.saveAll(donnees.distributions());
        applications.saveAll(donnees.applications());
    }

    static DonneesDeReference lire() throws IOException {
        // deux controles que jackson 3 n'active pas par defaut :
        //   champ INCONNU (faute de frappe dans une cle)  -> echec
        //   champ ABSENT  (cle oubliee dans un element)   -> echec
        // sans eux, une erreur de saisie deviendrait un null silencieux,
        // et une exigence materielle disparaitrait du filtre sans bruit
        JsonMapper lecteur = JsonMapper.builder()
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                .build();

        // try-with-resources : le flux est ferme meme en cas d'erreur
        try (InputStream flux = new ClassPathResource(FICHIER).getInputStream()) {
            return lecteur.readValue(flux, DonneesDeReference.class);
        }
    }
}