package be.linuxreco.catalog.infrastructure.persistence.mongo;

import be.linuxreco.catalog.domain.model.Application;
import be.linuxreco.catalog.domain.model.Distribution;
import be.linuxreco.catalog.domain.model.QuestionnaireAnswers;
import be.linuxreco.catalog.domain.model.RecommendationSession;
import be.linuxreco.catalog.domain.model.UseCase;
import java.util.Map;

// la TRADUCTION document -> domaine, pour les trois documents du
// catalogue, et domaine -> document pour les sessions, qu'on ecrit.
//
// une classe dediee, la ou l'adaptateur jpa garde ses traductions en
// methodes privees : le §5.3 et la US 136 demandent des mappeurs
// distincts, et une classe a part se teste sans demarrer mongo ni
// spring (DocumentMapperTest).
//
// visibilite PAQUETAGE (pas de "public") : seuls les adaptateurs mongo,
// voisins de ce fichier, ont le droit de s'en servir. aucune autre
// couche n'a a savoir qu'un document existe.
//
// final et constructeur prive : une boite a fonctions sans etat, qu'on
// n'instancie ni n'herite.
final class DocumentMapper {

    private DocumentMapper() {
    }

    static Distribution toDomain(DistributionDocument d) {
        // les poids peuvent manquer dans un document mal saisi. le
        // constructeur de Distribution fait Map.copyOf, qui leve une
        // NullPointerException sur null : on passe une map vide, comme
        // l'adaptateur jpa avec getOrDefault(..., Map.of())
        return new Distribution(
                d.id(),
                d.name(),
                d.version(),
                d.description(),
                d.websiteUrl(),
                d.desktopEnvironment(),
                d.minRamMb(),
                d.recommendedRamMb(),
                d.minStorageGb(),
                d.minCpuMhz(),
                d.minCpuCores(),
                d.difficultyLevel(),
                d.shipsProprietaryDrivers(),
                d.supports32bit(),
                d.isLightweight(),
                d.useCaseWeights() == null ? Map.of() : d.useCaseWeights());
    }

    static UseCase toDomain(UseCaseDocument d) {
        return new UseCase(d.id(), d.code(), d.label());
    }

    static Application toDomain(ApplicationDocument d) {
        return new Application(
                d.id(),
                d.name(),
                d.category(),
                toAvailability(d.linuxAvailability())
        );
    }

    // l'autre sens : le domaine devient un document, avant l'ecriture
    static RecommendationSessionDocument toDocument(RecommendationSession s) {
        QuestionnaireAnswers a = s.answers();
        return new RecommendationSessionDocument(
                s.id().toString(),
                s.createdAt(),
                new RecommendationSessionDocument.AnswersDocument(
                        a.ramMb(), a.storageGb(), a.cpuMhz(), a.cpuCores(),
                        a.is32bitOnly(), a.hasProprietaryGpu(), a.skillLevel(),
                        a.selectedUseCases(), a.prefersLightweight()),
                s.recommendedDistributionId());
    }

    // la chaine du document devient l'enum du domaine. meme choix que
    // JpaApplicationRepositoryAdapter : une valeur inconnue echoue
    // BRUYAMMENT, avec un message qui dit d'ou elle vient, plutot que
    // de retomber sur NONE et d'afficher "aucun equivalent" a tort.
    //
    // une difference avec mysql : ici, aucun CHECK en base ne filtre
    // les valeurs. ce controle est donc le SEUL rempart.
    private static Application.Availability toAvailability(String valeurEnBase) {
        try {
            return Application.Availability.valueOf(valeurEnBase);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalStateException(
                    "disponibilite inconnue dans mongo : " + valeurEnBase
                    + " (attendu ALL_DISTROS, DISTRO_SPECIFIC ou NONE)", e);
        }
    }
}