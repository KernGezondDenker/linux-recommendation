package be.linuxreco.catalog.infrastructure.persistence.mongo;

import be.linuxreco.catalog.domain.model.Application;
import be.linuxreco.catalog.domain.model.Distribution;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * la traduction document -> domaine, testee sans mongo ni spring.
 *
 * c'est l'interet d'avoir sorti le mappeur des adaptateurs : ces cas
 * limites (poids absents, disponibilite inconnue) se verifient en
 * quelques millisecondes, sans conteneur docker. le test d'integration
 * de T140 n'aura plus qu'a verifier la lecture reelle dans mongo.
 */
class DocumentMapperTest {

    @Test
    @DisplayName("traduit une distribution champ par champ, poids compris")
    void distribution_complete() {
        var doc = new DistributionDocument(1L, "Linux Mint", "22.3", "desc", "https://linuxmint.com/", "Cinnamon",
                2048, 4096, 20, null, null, 1, false, false, true,
                Map.of("OFFICE", 5, "GAMING", 2));

        Distribution d = DocumentMapper.toDomain(doc);

        assertEquals("Linux Mint", d.name());
        // le lien et le bureau sont deux String voisins : les inverser
        // dans le mappeur compilerait. on verifie donc les deux
        assertEquals("https://linuxmint.com/", d.websiteUrl());
        assertEquals("Cinnamon", d.desktopEnvironment());
        assertEquals(2048, d.minRamMb());
        assertEquals(null, d.minCpuMhz());
        assertEquals(5, d.useCaseWeights().get("OFFICE"));
        // true dans le document : un oubli dans le mappeur rendrait la
        // valeur par defaut false, d'ou le choix de tester true
        assertTrue(d.isLightweight());
    }

    // un document saisi a la main peut oublier ses poids : la
    // traduction doit rendre une map vide, pas planter dans Map.copyOf
    @Test
    @DisplayName("des poids absents deviennent une map vide")
    void poids_absents() {
        var doc = new DistributionDocument(1L, "Linux Mint", "22.3", "desc", null, "Cinnamon",
                2048, 4096, 20, null, null, 1, false, false, false,
                null);

        Distribution d = DocumentMapper.toDomain(doc);

        assertTrue(d.useCaseWeights().isEmpty());
    }

    @Test
    @DisplayName("la chaine de disponibilite devient l'enum du domaine")
    void disponibilite_connue() {
        var doc = new ApplicationDocument(1L, "GIMP", "Graphisme", "ALL_DISTROS", List.of());

        Application a = DocumentMapper.toDomain(doc);

        assertEquals(Application.Availability.ALL_DISTROS, a.linuxAvailability());
    }

    // l'echec doit etre BRUYANT et localisable : on verifie le type de
    // l'exception ET que le message nomme la base en cause
    @Test
    @DisplayName("refuse une disponibilite inconnue avec un message explicite")
    void disponibilite_inconnue() {
        var doc = new ApplicationDocument(1L, "GIMP", "Graphisme", "TOUT", List.of());

        var e = assertThrows(IllegalStateException.class, () -> DocumentMapper.toDomain(doc));

        assertTrue(e.getMessage().contains("mongo"));
    }

    // mongo n'impose aucun NOT NULL : un champ oublie arrive en null
    @Test
    @DisplayName("refuse une disponibilite absente")
    void disponibilite_absente() {
        var doc = new ApplicationDocument(1L, "GIMP", "Graphisme", null, List.of());

        assertThrows(IllegalStateException.class, () -> DocumentMapper.toDomain(doc));
    }
}