package be.linuxreco.catalog.infrastructure.rest;

import be.linuxreco.catalog.application.UseCaseService;
import be.linuxreco.catalog.domain.model.UseCase;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// la porte http des cas d'usage du questionnaire (§4.3).
//
// meme role que DistributionController : recevoir, appeler le service,
// renvoyer. aucune regle metier ici - le tri ou le masquage d'un cas
// d'usage iraient dans UseCaseService, pas dans ce fichier
@RestController
@RequestMapping("/api/v1/use-cases")
public class UseCaseController {

    private final UseCaseService service;

    public UseCaseController(UseCaseService service) {
        this.service = service;
    }

    // GET /api/v1/use-cases
    @GetMapping
    public List<Item> findAll() {
        return service.findAll().stream()
                .map(Item::from)
                .toList();
    }

    // la forme JSON renvoyee, distincte de l'objet du domaine.
    //
    // le domaine porte TROIS champs, le contrat n'en expose que DEUX :
    // l'id de la base ne sort pas. un client qui s'y serait accroche
    // aurait ete lie a notre persistance, et le changement de base
    // prevu au sprint 7 l'aurait casse.
    //
    // 'code' est la cle metier stable, celle que le moteur de scoring
    // cherche dans la matrice des poids ; 'label' est l'affichage, et
    // peut etre reformule sans rien casser (§6.2)
    public record Item(String code, String label) {

        static Item from(UseCase source) {
            return new Item(source.code(), source.label());
        }
    }
}