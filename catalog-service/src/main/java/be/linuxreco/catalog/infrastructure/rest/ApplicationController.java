package be.linuxreco.catalog.infrastructure.rest;

import be.linuxreco.catalog.application.ApplicationService;
import be.linuxreco.catalog.domain.model.Application;
import be.linuxreco.catalog.domain.model.Application.Availability;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

// la porte http des logiciels et de leurs alternatives (US-07, §4.3).
//
// meme role que UseCaseController : recevoir, appeler le service,
// renvoyer. aucune regle metier ici
@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    // GET /api/v1/applications
    //
    // tous les logiciels, windows et linux confondus : c'est l'ecran qui
    // choisit lesquels proposer, grace a linuxAvailability
    @GetMapping
    public List<Item> findAll() {
        return service.findAll().stream()
                .map(Item::from)
                .toList();
    }

    // GET /api/v1/applications/{id}/alternatives
    //
    // deux absences differentes (voir ApplicationService) :
    //   logiciel inconnu         -> 404
    //   logiciel sans alternative -> 200 avec une liste vide
    // les confondre ferait passer une mauvaise adresse pour une vraie
    // absence d'equivalent.
    //
    // le message ne contient que l'id envoye par l'appelant : il ne
    // divulgue rien
    @GetMapping("/{id}/alternatives")
    public List<Item> findAlternatives(@PathVariable Long id) {
        return service.findAlternatives(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "logiciel inconnu : " + id))
                .stream()
                .map(Item::from)
                .toList();
    }

    // la forme JSON renvoyee, distincte de l'objet du domaine.
    //
    // l'id RESTE expose, contrairement aux cas d'usage : le client en a
    // besoin pour demander /applications/{id}/alternatives.
    //
    // linuxAvailability garde le type enum du domaine : jackson ecrit
    // son nom (ALL_DISTROS, DISTRO_SPECIFIC ou NONE), et le compilateur
    // refuse toute autre valeur
    public record Item(
            Long id,
            String name,
            String category,
            Application.Availability linuxAvailability
    ) {

        static Item from(Application source) {
            return new Item(source.id(), source.name(), source.category(), source.linuxAvailability());
        }
    }
}