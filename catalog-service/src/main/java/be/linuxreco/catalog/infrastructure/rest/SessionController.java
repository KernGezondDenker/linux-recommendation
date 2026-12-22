package be.linuxreco.catalog.infrastructure.rest;

import be.linuxreco.catalog.application.SessionService;
import be.linuxreco.catalog.domain.model.QuestionnaireAnswers;
import be.linuxreco.catalog.domain.model.RecommendationSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// la porte http de l'historique (us #129), appelee par
// recommendation-service et jamais par le navigateur : nginx.conf ne
// relaie pas cette route vers catalog-service.
//
// la premiere route du catalogue qui recoit des donnees, donc la
// premiere a les valider (@Valid)
@RestController
@RequestMapping("/api/v1/sessions")
public class SessionController {

    private final SessionService service;

    public SessionController(SessionService service) {
        this.service = service;
    }

    // POST /api/v1/sessions
    //
    // 201 Created et pas 200 : une ressource vient d'etre creee. pas
    // d'en-tete Location : aucune route ne permet de relire une session
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Created create(@Valid @RequestBody Request request) {
        return Created.from(service.save(
                request.answers().toDomain(), request.recommendedDistributionId()));
    }

    // recommendedDistributionId est facultatif : un catalogue vide donne
    // un classement vide.
    // @Valid sur answers : sans lui, ses bornes ne seraient pas verifiees
    public record Request(@NotNull @Valid Answers answers, Long recommendedDistributionId) {
    }

    // memes bornes que RecommendationController.Request, dans l'autre
    // service : changer l'une oblige a changer l'autre. un champ inconnu
    // (nom, adresse...) est ignore par jackson, donc jamais enregistre
    public record Answers(
            @Min(128) @Max(1048576) int ramMb,
            @Min(1)   @Max(1048576) int storageGb,
            @Min(1)   @Max(100000)  int cpuMhz,
            @Min(1)   @Max(256)     int cpuCores,
            boolean is32bitOnly,
            boolean hasProprietaryGpu,
            @Min(1) @Max(5) int skillLevel,
            @NotNull @Size(max = 50) Set<@NotNull @Size(max = 30) String> selectedUseCases,
            boolean prefersLightweight
    ) {
        QuestionnaireAnswers toDomain() {
            return new QuestionnaireAnswers(
                    ramMb, storageGb, cpuMhz, cpuCores,
                    is32bitOnly, hasProprietaryGpu, skillLevel,
                    selectedUseCases, prefersLightweight);
        }
    }

    // l'identifiant et la date, rien d'autre : l'appelant connait deja
    // les reponses qu'il vient d'envoyer
    public record Created(UUID id, Instant createdAt) {

        static Created from(RecommendationSession source) {
            return new Created(source.id(), source.createdAt());
        }
    }
}
