package be.linuxreco.catalog.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import be.linuxreco.catalog.domain.model.Application;
import be.linuxreco.catalog.domain.model.Distribution;
import be.linuxreco.catalog.domain.model.UseCase;
import be.linuxreco.catalog.domain.port.ApplicationRepository;
import be.linuxreco.catalog.domain.port.DistributionRepository;
import be.linuxreco.catalog.domain.port.UseCaseRepository;
import com.jayway.jsonpath.JsonPath;

// le CONTRAT commun des deux bases (Taiga #143, US #141).
//
// chaque test ecrit ici tourne deux fois : une fois par sous-classe,
// donc une fois par profil (JpaRepositoryAdaptersIntegrationTest pour
// mysql, MongoRepositoryAdaptersIntegrationTest pour mongo). ajouter
// un test ici l'ajoute aux deux bases d'un coup : impossible d'oublier
// l'une des deux, comme avant cette classe (xubuntu n'etait teste que
// cote mysql, les cas d'usage et les applications que cote mongo).
//
// c'est la preuve automatisee du critere "base de donnees changeable
// sans impact sur l'application" (§5.3) : memes questions, memes
// reponses attendues, quel que soit l'adaptateur qui repond.
//
// abstraite : junit ne l'execute jamais seule, faute de profil elle
// n'aurait aucun adaptateur. son nom ne finit pas par "Test" pour que
// personne ne la prenne pour une classe de test a lancer.
//
// @SpringBootTest et non @DataJpaTest / @DataMongoTest : l'annotation
// doit etre commune aux deux bases, et la sous-etape suivante (#143)
// interroge l'api http, qui demande le contexte complet. elle est
// heritee par les sous-classes, qui n'ajoutent que leur profil et
// leur conteneur.
//
// @AutoConfigureMockMvc : fournit un MockMvc, un faux client http qui
// appelle les controleurs sans ouvrir de port reseau. la requete
// traverse tout le service (controleur, service metier, adaptateur,
// serialisation json) : c'est le test FONCTIONNEL de la tache #143.
@SpringBootTest
@AutoConfigureMockMvc
public abstract class ContratAdaptateursCatalogue {

    // les PORTS du domaine, jamais les adaptateurs : le contrat ignore
    // qui repond, exactement comme le code metier (§5.3, regle 3).
    // spring injecte l'adaptateur du profil actif, le seul qui existe.
    // protected : MongoRepositoryAdaptersIntegrationTest s'en sert pour
    // son test propre au chargeur.
    @Autowired
    protected DistributionRepository distributions;

    @Autowired
    protected UseCaseRepository useCases;

    @Autowired
    protected ApplicationRepository applications;
    // private : seul le contrat interroge l'api. les sous-classes ne
    // font que choisir la base
    @Autowired
    private MockMvc mockMvc;

    // ---- distributions ----

    // V2 insere cinq distributions, V7 ajoute Xubuntu, V11 huit autres ;
    // le json de mongo reprend les memes quatorze
    @Test
    void charge_les_quatorze_distributions_de_reference() {
        assertThat(distributions.findAll())
                .extracting(Distribution::name)
                .containsExactlyInAnyOrder("Linux Mint", "Ubuntu Studio",
                        "Fedora Workstation", "CachyOS", "Zorin OS Education",
                        "Xubuntu", "Ubuntu", "MX Linux", "Bazzite", "Manjaro",
                        "Debian", "antiX", "Arch Linux", "Gentoo");
    }

    // chaque distribution doit porter ses cinq axes : cote mysql par la
    // jointure distribution_use_case / use_case, cote mongo par la map
    // du document
    @Test
    void chaque_distribution_a_ses_cinq_poids() {
        assertThat(distributions.findAll())
                .allSatisfy(d -> assertThat(d.useCaseWeights())
                .containsOnlyKeys("OFFICE", "GAMING", "CREATIVE", "DEVELOPMENT", "EDUCATION"));
    }

    // V2 donnait EDUCATION = 2 a Mint et Fedora ; V3 les a recodes, et
    // le json a ete aligne. si on lit encore 2, une des deux sources n'a
    // pas suivi le recodage
    @Test
    void les_poids_refletent_la_migration_v3() {
        assertThat(parNom("Linux Mint").useCaseWeights())
                .containsEntry("EDUCATION", 4);
        assertThat(parNom("Fedora Workstation").useCaseWeights())
                .containsEntry("EDUCATION", 3);
    }

    // V5 aligne les exigences et les versions sur le releve (PR #52).
    // cote mysql, une valeur de V2 voudrait dire qu'un UPDATE n'a touche
    // aucune ligne (nom mal orthographie dans le WHERE), sans erreur de
    // flyway ; cote mongo, que le json n'a pas ete mis a jour
    @Test
    void les_exigences_refletent_la_migration_v5() {
        Distribution fedora = parNom("Fedora Workstation");
        assertThat(fedora.version()).isEqualTo("45");
        assertThat(fedora.minRamMb()).isEqualTo(4096);
        assertThat(fedora.recommendedRamMb()).isEqualTo(8192);
        assertThat(fedora.minStorageGb()).isEqualTo(15);
        assertThat(fedora.minCpuMhz()).isEqualTo(2000);
        assertThat(fedora.minCpuCores()).isEqualTo(2);

        Distribution studio = parNom("Ubuntu Studio");
        assertThat(studio.minCpuCores()).isNull();
        assertThat(studio.difficultyLevel()).isEqualTo(1);

        assertThat(parNom("Zorin OS Education").version()).isEqualTo("18.2");
        assertThat(parNom("CachyOS").version()).isEqualTo("261123");
    }

    // V7 insere Xubuntu. valeurs : registre des attributions §1 a §4
    // (GAMING et CREATIVE a 3 apres le controle par double codage du
    // 19/12/2026). ce test n'existait que cote mysql avant #143
    @Test
    void xubuntu_porte_les_valeurs_du_registre() {
        Distribution xubuntu = parNom("Xubuntu");
        assertThat(xubuntu.useCaseWeights()).containsExactlyInAnyOrderEntriesOf(Map.of(
                "OFFICE", 4, "GAMING", 3, "CREATIVE", 3,
                "DEVELOPMENT", 4, "EDUCATION", 3));
        assertThat(xubuntu.difficultyLevel()).isEqualTo(1);
        assertThat(xubuntu.minRamMb()).isEqualTo(1024);
        assertThat(xubuntu.minStorageGb()).isEqualTo(9);
        // 1,5 GHz double coeur = configuration recommandee, pas minimale
        assertThat(xubuntu.minCpuMhz()).isNull();
        assertThat(xubuntu.minCpuCores()).isNull();
        assertThat(xubuntu.shipsProprietaryDrivers()).isTrue();
    }

    // V6 ajoute is_lightweight (FALSE par defaut), V7 la met a TRUE pour
    // Xubuntu, V11 pour antiX (registre §2). zero distribution legere : le
    // champ n'est pas branche (mapping jpa ou DocumentMapper). MX Linux
    // n'en fait pas partie : le projet se dit "mid-weight"
    @Test
    void seules_xubuntu_et_antix_sont_legeres() {
        assertThat(distributions.findAll())
                .filteredOn(Distribution::isLightweight)
                .extracting(Distribution::name)
                .containsExactlyInAnyOrder("Xubuntu", "antiX");
    }

    // avant V11, aucune distribution n'acceptait une machine 32 bits : le
    // moteur passait toujours par le repli RG-01 (registre §2)
    @Test
    void seules_antix_et_gentoo_acceptent_le_32_bits() {
        assertThat(distributions.findAll())
                .filteredOn(Distribution::supports32bit)
                .extracting(Distribution::name)
                .containsExactlyInAnyOrder("antiX", "Gentoo");
    }

    // cahier §6.3 : le catalogue couvre les cinq niveaux de difficulte.
    // avant V11, il n'avait que les niveaux 1 et 3
    @Test
    void le_catalogue_couvre_les_cinq_niveaux_de_difficulte() {
        assertThat(distributions.findAll())
                .extracting(Distribution::difficultyLevel)
                .contains(1, 2, 3, 4, 5);
    }

    // la fiche du front en fera un lien cliquable. la colonne accepte
    // null : ce test signale une distribution ajoutee sans lien, ou avec
    // un lien http non chiffre
    @Test
    void chaque_distribution_a_un_lien_officiel_en_https() {
        assertThat(distributions.findAll())
                .allSatisfy(d -> assertThat(d.websiteUrl()).startsWith("https://"));
    }

    // V8 corrige GAMING (4 -> 3) et CREATIVE (2 -> 3) pour Fedora
    // Workstation, d'apres le controle par double codage du 19/12/2026
    // (registre des attributions §4). les cinq poids sont verifies, et
    // pas seulement les deux corriges : un UPDATE au WHERE trop large
    // modifierait un autre axe sans erreur. cote mysql, 4 ou 2 voudrait
    // dire que l'UPDATE n'a touche aucune ligne ; cote mongo, que le
    // json n'a pas suivi la migration
    @Test
    void les_poids_refletent_la_migration_v8() {
        Distribution fedora = parNom("Fedora Workstation");
        assertThat(fedora.useCaseWeights()).containsExactlyInAnyOrderEntriesOf(Map.of(
                "OFFICE", 4,
                "GAMING", 3,
                "CREATIVE", 3,
                "DEVELOPMENT", 5,
                "EDUCATION", 3
        ));
    }

    // V12 revoit trois notes de CachyOS (registre des attributions §3 et
    // §4, #217 et #218). les cinq poids sont verifies, et pas seulement
    // les deux corriges : un WHERE trop large toucherait un autre axe.
    // Fedora Workstation sert de temoin : elle doit rester a 3
    @Test
    void les_notes_de_cachyos_refletent_la_migration_v12() {
        Distribution cachyos = parNom("CachyOS");
        assertThat(cachyos.difficultyLevel()).isEqualTo(4);
        assertThat(cachyos.useCaseWeights()).containsExactlyInAnyOrderEntriesOf(Map.of(
                "OFFICE", 4,
                "GAMING", 4,
                "CREATIVE", 4,
                "DEVELOPMENT", 4,
                "EDUCATION", 3
        ));
        assertThat(parNom("Fedora Workstation").difficultyLevel()).isEqualTo(3);
    }

    // une exigence non publiee par l'editeur reste NULL en base (§6.2) :
    // elle doit arriver null dans le domaine, et non 0.
    // mint ne publie plus de ram recommandee pour la 22.3 (V5)
    @Test
    void une_exigence_non_publiee_reste_null() {
        Distribution mint = parNom("Linux Mint");
        assertThat(mint.recommendedRamMb()).isNull();
        assertThat(mint.minRamMb()).isEqualTo(2048);
    }

    // l'identifiant est relu par le nom, jamais ecrit en dur : il vient
    // de l'AUTO_INCREMENT cote mysql et du json cote mongo, et le test
    // ne doit presumer ni de l'un ni de l'autre
    @Test
    void findById_rend_la_distribution_avec_ses_poids() {
        Long id = parNom("CachyOS").id();

        assertThat(distributions.findById(id)).hasValueSatisfying(d -> {
            assertThat(d.name()).isEqualTo("CachyOS");
            assertThat(d.useCaseWeights()).containsEntry("GAMING", 4);
        });
    }

    // l'absence doit traverser l'adaptateur comme un Optional vide
    @Test
    void findById_rend_vide_pour_un_identifiant_inconnu() {
        assertThat(distributions.findById(999_999L)).isEmpty();
    }

    // ---- cas d'usage ----

    // les cinq codes sont la cle de jointure avec les poids des
    // distributions : un code manquant ou renomme ferait tomber le
    // score de ce cas a zero, sans aucune erreur.
    // teste seulement cote mongo avant #143
    @Test
    void charge_les_cinq_cas_d_usage() {
        assertThat(useCases.findAll())
                .extracting(UseCase::code)
                .containsExactlyInAnyOrder("OFFICE", "GAMING", "CREATIVE", "DEVELOPMENT", "EDUCATION");
    }

    // V4 a ajoute les accents aux libelles. on en verifie un pour
    // s'assurer que la chaine reste en utf-8 de bout en bout : fichier
    // sql et connexion jdbc cote mysql, fichier json cote mongo
    @Test
    void les_libelles_gardent_leurs_accents() {
        assertThat(useCases.findAll())
                .extracting(UseCase::label)
                .contains("Jeux vidéo");
    }

    // ---- applications ----

    // les alternatives sont une table de liaison cote mysql et une liste
    // d'identifiants dans le document cote mongo : chaque adaptateur doit
    // les resoudre en applications completes, et pas seulement en ids.
    // teste seulement cote mongo avant #143
    @Test
    void findAlternatives_rend_gimp_et_krita_pour_photoshop() {
        Long id = applications.findAll().stream()
                .filter(a -> a.name().equals("Adobe Photoshop"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("application absente : Adobe Photoshop"))
                .id();

        assertThat(applications.findAlternatives(id))
                .extracting(Application::name)
                .containsExactlyInAnyOrder("GIMP", "Krita");
    }

    // un id inconnu ne doit pas lever d'exception : la liste vide dit
    // "pas d'alternative connue", sur les deux bases
    @Test
    void findAlternatives_rend_vide_pour_une_application_inconnue() {
        assertThat(applications.findAlternatives(999_999L)).isEmpty();
    }

    // ---- api http : la meme reponse sur les deux bases ----
    //
    // le client (recommendation-service, puis le front) ne voit que ce
    // json : s'il est identique en mysql et en mongo, la bascule est
    // invisible pour lui (NF-03). les fichiers de src/test/resources/
    // attendu/ sont la reponse de reference, relevee le 21/12/2026 et
    // identique octet pour octet sur les deux profils.
    //
    // LENIENT et non STRICT, pour deux raisons :
    // - l'ordre du tableau n'est pas un contrat : findAll() n'a pas
    //   d'ORDER BY, et le moteur trie lui-meme les distributions ;
    // - un champ EN PLUS serait tolere, mais les deux profils passent
    //   par le meme record Item : ils ne peuvent pas differer sur la
    //   liste des champs, que DistributionControllerTest verifie deja.
    // chaque valeur attendue, elle, doit etre exacte, null compris.
    //
    // a mettre a jour avec chaque migration qui change le catalogue,
    // en meme temps que le json de mongo (DonneesDeReferenceConcordanceTest)

    // GET /api/v1/distributions : les quatorze distributions, tous champs
    // et tous poids compris
    @Test
    void l_api_rend_les_distributions_attendues() throws Exception {
        mockMvc.perform(get("/api/v1/distributions"))
                .andExpect(status().isOk())
                .andExpect(content().json(lireAttendu("distributions.json"), JsonCompareMode.LENIENT));
    }

    // GET /api/v1/use-cases : les cinq cas d'usage, libelles accentues
    // compris. un accent casse dans la chaine http se verrait ici, et
    // non dans les_libelles_gardent_leurs_accents, qui s'arrete au port
    @Test
    void l_api_rend_les_cas_d_usage_attendus() throws Exception {
        mockMvc.perform(get("/api/v1/use-cases"))
                .andExpect(status().isOk())
                .andExpect(content().json(lireAttendu("cas-d-usage.json"), JsonCompareMode.LENIENT));
    }

    // GET /api/v1/applications : tous les logiciels, windows et linux.
    // les alternatives sont verifiees plus haut, au niveau du port
    @Test
    void l_api_rend_les_logiciels_attendus() throws Exception {
        mockMvc.perform(get("/api/v1/applications"))
                .andExpect(status().isOk())
                .andExpect(content().json(lireAttendu("applications.json"), JsonCompareMode.LENIENT));
    }

    // ---- historique des recommandations (#132) ----

    // POST /api/v1/sessions, puis relecture DIRECTE dans la base : aucune
    // route ne lit les sessions, et relire par l'adaptateur ne prouverait
    // pas ce qui est reellement ecrit.
    // la comparaison des reponses est STRICTE : un champ en plus, donc
    // peut-etre nominatif, ferait echouer le test (RG-05)
    @Test
    void une_session_envoyee_est_enregistree_sans_rien_de_nominatif() throws Exception {
        Long mint = parNom("Linux Mint").id();
        Instant avant = Instant.now();

        String reponse = envoyerSession("""
                {"answers":{"nom":"Jean Dupont", "ramMb":8192, "storageGb":256,
                  "cpuMhz":2400, "cpuCores":4, "is32bitOnly":false,
                  "hasProprietaryGpu":true, "skillLevel":2,
                  "selectedUseCases":["OFFICE", "Jean Dupont"],
                  "prefersLightweight":true},
                 "recommendedDistributionId":%d}
                """.formatted(mint))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        SessionEnBase session = lireSession(JsonPath.read(reponse, "$.id"));

        assertThat(session.recommendedDistributionId()).isEqualTo(mint);
        // en UTC sur les deux bases, quel que soit le fuseau du poste.
        // une seconde de marge : la date est tronquee a la seconde
        assertThat(session.createdAt()).isBetween(avant.minusSeconds(1), Instant.now());
        JSONAssert.assertEquals("""
                {"ramMb":8192, "storageGb":256, "cpuMhz":2400, "cpuCores":4,
                 "is32bitOnly":false, "hasProprietaryGpu":true, "skillLevel":2,
                 "selectedUseCases":["OFFICE"], "prefersLightweight":true}
                """, session.answers(), JSONCompareMode.STRICT);
    }

    // mysql a une cle etrangere, mongo non : la reponse doit pourtant
    // etre la meme
    @Test
    void une_session_pour_une_distribution_inconnue_est_refusee() throws Exception {
        envoyerSession("""
                {"answers":{"ramMb":8192, "storageGb":256, "cpuMhz":2400,
                  "cpuCores":4, "is32bitOnly":false, "hasProprietaryGpu":true,
                  "skillLevel":2, "selectedUseCases":["OFFICE"],
                  "prefersLightweight":false},
                 "recommendedDistributionId":999999}
                """)
                .andExpect(status().isUnprocessableContent());
    }

    private ResultActions envoyerSession(String corps) throws Exception {
        return mockMvc.perform(post("/api/v1/sessions")
                .contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    // une session telle que la base la contient. public : les sous-classes,
    // dans d'autres paquetages, doivent pouvoir la construire
    public record SessionEnBase(Instant createdAt, String answers, Long recommendedDistributionId) {
    }

    // chaque base se lit avec son propre outil : a la sous-classe de le
    // fournir
    protected abstract SessionEnBase lireSession(String id);

    // protected : utilisable par les sous-classes si un test propre a
    // une base en a besoin
    protected Distribution parNom(String nom) {
        return distributions.findAll().stream()
                .filter(d -> d.name().equals(nom))
                .findFirst()
                .orElseThrow(() -> new AssertionError("distribution absente : " + nom));
    }

    // lit une reponse de reference dans src/test/resources/attendu/.
    // utf-8 explicite : sans lui, java prendrait l'encodage du systeme,
    // et "Jeux vidéo" deviendrait illisible sur un poste mal regle.
    // un fichier absent leve une AssertionError qui dit lequel, plutot
    // qu'un NullPointerException sans indice
    private String lireAttendu(String fichier) throws IOException {
        try (InputStream flux = getClass().getResourceAsStream("/attendu/" + fichier)) {
            if (flux == null) {
                throw new AssertionError("fichier attendu absent : " + fichier);
            }
            return new String(flux.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
