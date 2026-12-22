package be.linuxreco.catalog.application;

import be.linuxreco.catalog.domain.model.QuestionnaireAnswers;
import be.linuxreco.catalog.domain.model.RecommendationSession;
import be.linuxreco.catalog.domain.model.UseCase;
import be.linuxreco.catalog.domain.port.DistributionRepository;
import be.linuxreco.catalog.domain.port.RecommendationSessionRepository;
import be.linuxreco.catalog.domain.port.UseCaseRepository;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

// l'historisation anonyme des recommandations (F7).
//
// contrairement a UseCaseService, celui-ci porte de vraies regles. elles
// vivent ici, et pas dans les adaptateurs, pour valoir a l'identique en
// mysql et en mongo
@Service
public class SessionService {

    private final RecommendationSessionRepository sessions;
    private final DistributionRepository distributions;
    private final UseCaseRepository useCases;

    public SessionService(RecommendationSessionRepository sessions,
                          DistributionRepository distributions,
                          UseCaseRepository useCases) {
        this.sessions = sessions;
        this.distributions = distributions;
        this.useCases = useCases;
    }

    /** enregistre une recommandation et rend la session creee. */
    public RecommendationSession save(QuestionnaireAnswers answers,
                                      Long recommendedDistributionId) {

        // mysql refuserait un id inconnu (cle etrangere), mongo
        // l'accepterait en silence : verifier ici donne la meme reponse
        // sur les deux bases
        if (recommendedDistributionId != null
                && distributions.findById(recommendedDistributionId).isEmpty()) {
            throw new UnknownDistributionException(recommendedDistributionId);
        }

        var session = RecommendationSession.create(
                keepKnownUseCases(answers), recommendedDistributionId);
        sessions.save(session);
        return session;
    }

    // RG-05 : selectedUseCases est le seul champ de texte libre. un appel
    // direct a l'api pourrait y glisser un nom ("Jean Dupont") : seuls
    // les codes du catalogue sont gardes, le reste est ignore
    private QuestionnaireAnswers keepKnownUseCases(QuestionnaireAnswers a) {
        Set<String> knownCodes = useCases.findAll().stream()
                .map(UseCase::code)
                .collect(Collectors.toSet());

        Set<String> kept = a.selectedUseCases().stream()
                .filter(knownCodes::contains)
                .collect(Collectors.toSet());

        return new QuestionnaireAnswers(
                a.ramMb(), a.storageGb(), a.cpuMhz(), a.cpuCores(),
                a.is32bitOnly(), a.hasProprietaryGpu(), a.skillLevel(),
                kept, a.prefersLightweight());
    }
}
