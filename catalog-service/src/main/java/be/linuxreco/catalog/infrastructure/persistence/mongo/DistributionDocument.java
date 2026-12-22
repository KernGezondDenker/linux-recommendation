package be.linuxreco.catalog.infrastructure.persistence.mongo;

import java.util.Map;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// la forme DOCUMENT d'une distribution, telle que mongodb la stocke.
//
// troisieme classe pour la meme notion, et c'est voulu (regle 2 du
// §5.3) : domain.model.Distribution ne connait aucune base,
// DistributionJpaEntity porte les contraintes de jpa, et ce record
// porte celles de mongo. mutualiser deux de ces classes ramenerait
// le couplage que l'architecture cherche a supprimer.
//
// un record ici, alors que l'entite jpa est une classe : hibernate
// exige un constructeur vide et des champs modifiables, mongo non.
// spring data mongodb construit l'objet par son constructeur
// canonique, donc rien n'oblige a sacrifier l'immuabilite. l'ecart
// entre les deux fichiers montre justement que chaque adaptateur a
// ses propres contraintes, et qu'elles restent confinees chez lui.
//
// aucune validation ici : le constructeur compact du domaine controle
// deja le nom et la difficulte au moment de la traduction. la dupliquer
// creerait deux regles a tenir synchronisees pour une seule exigence.
@Document(collection = "distributions")
public record DistributionDocument(

        // un Long, et non l'ObjectId que mongo genererait par defaut.
        // les identifiants restent ceux de mysql : GET
        // /api/v1/distributions/1 renvoie la meme distribution quelle
        // que soit la base, et recommendation-service, qui attend un
        // Long, ne voit aucune difference (demonstration #141)
        @Id Long id,

        String name,
        String version,
        String description,
        // null accepte, mais la cle doit exister dans le json : le
        // chargeur refuse une cle oubliee
        String websiteUrl,
        String desktopEnvironment,

        // Integer et non int, comme dans l'entite jpa : une exigence
        // non publiee par l'editeur reste absente (null) au lieu de
        // devenir un zero qui fausserait le filtre (§6.2)

        Integer minRamMb,
        Integer recommendedRamMb,
        Integer minStorageGb,
        Integer minCpuMhz,
        Integer minCpuCores,

        int difficultyLevel,
        boolean shipsProprietaryDrivers,
        boolean supports32bit,

        // boolean primitif, comme dans le domaine. attention : une cle
        // isLightweight OUBLIEE dans le json ne deviendrait pas false en
        // silence, le chargeur la refuse (FAIL_ON_MISSING_CREATOR_PROPERTIES).
        // chaque entree de donnees-de-reference.json doit donc la porter
        boolean isLightweight,

        // les poids sont EMBARQUES dans le document, la ou mysql les
        // range dans la table d'association distribution_use_case.
        // ils n'ont aucun sens sans leur distribution et sont toujours
        // lus avec elle : un seul document suffit, sans jointure ni
        // requete supplementaire (l'adaptateur jpa a besoin de
        // findAllUseCaseWeights pour obtenir le meme resultat)
        Map<String, Integer> useCaseWeights
) {
}