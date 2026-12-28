package be.linuxreco.catalog.infrastructure.persistence.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// la forme DOCUMENT d'un cas d'usage.
//
// meme raisonnement que DistributionDocument : un record distinct du
// domaine et de l'entite jpa (regle 2 du §5.3), sans validation,
// puisque le constructeur compact de UseCase s'en charge.
//
// le code (OFFICE, GAMING...) est la cle que le moteur cherche dans
// les poids des distributions : il doit etre identique a celui de
// mysql, sinon les scores tomberaient a zero sans message d'erreur.
@Document(collection = "use_cases")
public record UseCaseDocument(

        // Integer et non Long, comme use_case.id en mysql (exception
        // au typage des cles, §6.2) : le domaine attend un Integer
        @Id Integer id,

        // aucune contrainte cote mongo, contrairement au UNIQUE de
        // mysql : c'est mongo/donnees-de-reference.json qui garantit
        // l'unicite des codes
        String code,
        String label
) {
}