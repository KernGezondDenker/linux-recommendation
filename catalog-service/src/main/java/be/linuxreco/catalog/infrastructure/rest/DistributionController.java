package be.linuxreco.catalog.infrastructure.rest;

import java.util.Map;
import be.linuxreco.catalog.application.DistributionService;
import be.linuxreco.catalog.domain.model.Distribution;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// la porte http du service.
//
// son role se limite a trois gestes : recevoir la requête, appeler le
// service metier, renvoyer le resultat. AUCUNE règle metier ici, elles
// sont dans le paquetage application
@RestController   // = @Controller + conversion automatique en json
@RequestMapping("/api/v1/distributions")
// le préfixe /api/v1 versionne le CONTRAT D'INTERFACE: la forme des
// données échangées, rien à voir avec le nom de la base
// (linux_distro_reco) ni avec le numero de version du logiciel.
// le jour ou on changera la forme d'une réponse, on publiera /api/v2 en laissant
// vivre /api/v1 le temps de la transition
public class DistributionController {

    private final DistributionService service;

    public DistributionController(DistributionService service) {
        this.service = service;
    }

    // GET /api/v1/distributions
    @GetMapping
    public List<Item> findAll() {
        return service.findAll().stream()
                .map(Item::from)
                .toList();
    }

    // la forme JSON renvoyee, distincte de l'objet du domaine (#38).
    //
    // ATTENTION : contrairement aux cas d'usage, l'id RESTE expose.
    // recommendation-service le lit via CatalogClient, et le front
    // s'en sert comme cle de liste sous le nom distributionId. un dto
    // ne sert pas a cacher l'id par principe : il sert a rendre le
    // contrat EXPLICITE, pour qu'un renommage de champ metier ne
    // casse plus silencieusement les clients.
    //
    // l'ordre des composants reproduit exactement celui du domaine :
    // jackson serialise dans l'ordre de declaration, donc le json
    // produit est identique a l'ancien, au caractere pres
    public record Item(
            Long id,
            String name,
            String version,
            String description,
            // le site officiel, pour la fiche du front (F5). peut etre
            // null. CatalogClient ignore ce champ, comme la description
            String websiteUrl,
            String desktopEnvironment,
            Integer minRamMb,
            Integer recommendedRamMb,
            Integer minStorageGb,
            Integer minCpuMhz,
            Integer minCpuCores,
            int difficultyLevel,
            boolean shipsProprietaryDrivers,
            boolean supports32bit,
            // nouveau champ (#174), lu par recommendation-service en #175
            // pour le bonus de legerete. ajouter un champ ne casse aucun
            // client : CatalogClient ignore deja ceux qu'il ne lit pas
            boolean isLightweight,
            Map<String, Integer> useCaseWeights
    ) {

        static Item from(Distribution source) {
            return new Item(
                    source.id(), source.name(), source.version(),
                    source.description(), source.websiteUrl(), source.desktopEnvironment(),
                    source.minRamMb(), source.recommendedRamMb(),
                    source.minStorageGb(), source.minCpuMhz(),
                    source.minCpuCores(), source.difficultyLevel(),
                    source.shipsProprietaryDrivers(), source.supports32bit(),
                    source.isLightweight(), source.useCaseWeights());
        }
    }
}

