package be.linuxreco.recommendation.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public final class ScoringEngine 
{

    static final int USAGE_AMPLITUDE         = 40;
    static final int SKILL_PENALTY_PER_LEVEL = 10;   // max 40 (ecart de 4)
    static final int COMFORT_BONUS           = 10;
    static final int LIGHTWEIGHT_BONUS       = 10;   // us #170, decision #72
    static final int WEIGHT_MIN = 1;
    static final int WEIGHT_MAX = 5;
    // etendue du brut : -55 a +70, soit 125 points (cahier §2.3)
    //   min = 0 (usage) - 40 (competence) + 0 (confort) - 15 (pilotes) + 0 (legerete)
    //   max = 40 (usage) + 0 (competence) + 10 (confort) + 10 (pilotes) + 10 (legerete)
    static final int RAW_MIN = -55;
    static final int RAW_MAX =  70;
    static final int MAX_RESULTS = 3;

    // ordre du classement. sans departage, le tri stable garde l'ordre de
    // la liste recue, donc celui de findAll(), que ni mysql ni mongo ne
    // garantissent : deux bases pourraient montrer deux classements.
    // a score egal, la distribution qui laisse le plus de marge a la
    // machine passe devant (regle decidee a deux, #199) : ram minimale, puis
    // frequence minimale. une exigence non publiee passe en DERNIER :
    // inconnue ne veut pas dire legere. c'est l'inverse du repli RG-01
    // (plus bas), qui compte une exigence absente comme 0, et c'est voulu :
    // RG-01 cherche a ne pas ECARTER une distribution pour un seuil non
    // annonce, le departage cherche a ne pas la FAVORISER. le nom puis l'id
    // rendent l'ordre total : deux candidates ne sont jamais ex aequo
    static final Comparator<Scored> RANKING =
            Comparator.comparingInt(Scored::rawScore).reversed()
                    .thenComparing(s -> s.distribution().minRamMb(),
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(s -> s.distribution().minCpuMhz(),
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(s -> s.distribution().name())
                    .thenComparing(s -> s.distribution().id());

    public record Scored
    (
            DistributionCandidate distribution,
            int rawScore,
            int finalScore,
            List<Reason> reasons
    ) {
    }

    public record Recommendation(List<Scored> results, boolean fallbackApplied) {
        public Recommendation {
            results = List.copyOf(results);
        }
    }


    static boolean isCompatible(DistributionCandidate d, UserProfile p) 
    {
        if (!satisfies(p.ramMb(),     d.minRamMb()))     return false;
        if (!satisfies(p.storageGb(), d.minStorageGb())) return false;
        if (!satisfies(p.cpuMhz(),    d.minCpuMhz()))    return false;
        if (!satisfies(p.cpuCores(),  d.minCpuCores()))  return false;
        if (!supportsArchitecture(d, p))                 return false;

        return true;
    }

    private static boolean supportsArchitecture(DistributionCandidate d, UserProfile p)
    {
        return !p.is32bitOnly() || d.supports32bit();
    }

    // true si l'editeur annonce au moins un minimum. la ram RECOMMANDEE ne
    // compte pas : elle dit ou le systeme est a l'aise, pas s'il tourne
    static boolean publishesRequirement(DistributionCandidate d)
    {
        return d.minRamMb() != null
                || d.minStorageGb() != null
                || d.minCpuMhz() != null
                || d.minCpuCores() != null;
    }

    // true si l'exigence est absente, ou si la machine la satisfait
    private static boolean satisfies(int declared, Integer requirement) 
    {
        return requirement == null || declared >= requirement;
    }

    
    static double normalize(double value, double min, double max, double amplitude) 
    {
        if (max == min) return 0;   // garde-fou : jamais de division par zero
        return (value - min) / (max - min) * amplitude;
    }

    // critere 1: adequation a l'usage
    // on moyenne les poids que CETTE distro donne aux usages coches
    static int usageScore(DistributionCandidate d, UserProfile p) 
    {

        // aucun usage coche : le critere ne rapporte rien
        if (p.selectedUseCases().isEmpty()) return 0;


        double mean = p.selectedUseCases().stream()
                .mapToInt(code -> d.useCaseWeights().getOrDefault(code, WEIGHT_MIN))
                .average()
                .orElse(WEIGHT_MIN);

        return (int) Math.round(normalize(mean, WEIGHT_MIN, WEIGHT_MAX, USAGE_AMPLITUDE));
    }

    // critère 2: ecart de competence 
    // toujours negatif ou nul. recommander arch a un debutant est l'erreur
    // la plus grave que l'outil puisse faire
    static int skillScore(DistributionCandidate d, UserProfile p) 
    {
        return -SKILL_PENALTY_PER_LEVEL * Math.abs(d.difficultyLevel() - p.skillLevel());
    }

    // critère 3: confort materiel
    // binaire : 0 ou +10, rien entre les deux. il y a bien un effet de
    // seuil (une machine juste sous la ram recommandee obtient 0), assume :
    // le critere ne pese que 10 points sur 125 (cahier des charges §2.3)
    static int comfortScore(DistributionCandidate d, UserProfile p) 
    {

        // ram recommandee non publiee : on ne peut pas affirmer que la
        // machine depasse un seuil qui n'existe pas
        if (d.recommendedRamMb() == null) return 0;

        return p.ramMb() >= d.recommendedRamMb() ? COMFORT_BONUS : 0;
    }

    // critère 4 : les pilotes graphiques
    //
    //   gpu sans pilote proprietaire   ->  0 dans tous les cas
    //   gpu proprietaire, niveau 1-2   ->  +10 si fourni, -15 sinon
    //   gpu proprietaire, niveau 3-5   ->   +5 si fourni,   0 sinon

    static int driverScore(DistributionCandidate d, UserProfile p) 
    {

        // pas de carte nvidia : situation neutre
        if (!p.hasProprietaryGpu()) return 0;

        boolean beginner = p.skillLevel() <= 2;

        if (d.shipsProprietaryDrivers()) {
            // pour un debutant c'est la difference entre un systeme qui
            // marche et un abandon. pour un autonome, une commodite
            return beginner ? 10 : 5;
        }
        return beginner ? -15 : 0;
    }

    // critère 5 : vocation de legerete (us #170)
    //
    //                       distribution legere   non legere
    //   case cochee                 +10                0
    //   case non cochee               0                0
    //
    // jamais de malus : une case non cochee ne doit RIEN changer au
    // classement d'avant (c'est ce qui rend le champ facultatif sans
    // risque pour les anciens appels). borne a +10 : l'intention departage
    // des distributions proches, elle ne renverse pas l'usage (40 points)
    static int lightweightScore(DistributionCandidate d, UserProfile p)
    {
        return p.prefersLightweight() && d.isLightweight() ? LIGHTWEIGHT_BONUS : 0;
    }

    // PHASE 3: ramener le brut sur 0-100 
    static int toFinalScore(int rawScore) 
    {
        return (int) Math.round(normalize(rawScore, RAW_MIN, RAW_MAX, 100));
    }

    // calcule le score d'UNE distribution, et la liste de ses motifs
    public static Scored score(DistributionCandidate d, UserProfile p) 
    {

        int usage   = usageScore(d, p);
        int skill   = skillScore(d, p);
        int comfort = comfortScore(d, p);
        int driver  = driverScore(d, p);
        int light   = lightweightScore(d, p);

        int raw = usage + skill + comfort + driver + light;

        List<Reason> reasons = new ArrayList<>();
        if (usage   > 0) reasons.add(Reason.USAGE_MATCH);
        // l'ecart de competence produit TOUJOURS un motif, y compris quand il est nul (§2.3, v2.9).
        // Son échelle va de -40 à 0 : zéro n'y est pas
        // l'absence de contribution mais la correspondance EXACTE entre la
        // difficulte et le niveau declare - l'information la plus
        // favorable du bareme. la taire reviendrait a cacher la meilleure
        // nouvelle

        // on compare les niveaux eux-memes : skillScore() prend une valeur
        // absolue et perd le sens de l'ecart
        if (d.difficultyLevel() > p.skillLevel()) {
            reasons.add(Reason.SKILL_HARDER);
        } else if (d.difficultyLevel() < p.skillLevel()) {
            reasons.add(Reason.SKILL_EASIER);
        } else {
            reasons.add(Reason.SKILL_MATCH);
        }
        if (comfort > 0) reasons.add(Reason.HARDWARE_COMFORT);
        if (driver  > 0) reasons.add(Reason.DRIVERS_INCLUDED);
        if (driver  < 0) reasons.add(Reason.DRIVERS_MANUAL);
        if (light   > 0) reasons.add(Reason.LIGHTWEIGHT_WISH);

        // List.copyOf rend la liste non modifiable : personne ne pourra
        // ajouter un motif apres coup
        return new Scored(d, raw, toFinalScore(raw), List.copyOf(reasons));
    }

    // c'est le point d'entrée: filtre, classe, renvoie les trois meilleurs
    public static Recommendation recommend(List<DistributionCandidate> candidates, UserProfile profile) {

        // phase 1
        List<DistributionCandidate> eligible = candidates.stream().filter(d -> isCompatible(d, profile)).toList();

        // RG-01 : une réponse est TOUJOURS produite, avec un avertissement si
        // rien ne garantit qu'une distribution tourne sur cette machine.
        //
        // "liste vide" ne suffit pas a le decider : une distribution qui ne
        // publie aucune exigence (Gentoo, Manjaro) passe la phase 1 sur
        // TOUTE machine. la liste n'est alors jamais vide, et
        // l'avertissement ne s'affiche jamais. il faut donc au moins une
        // compatible qui publie quelque chose. noneMatch rend true sur une
        // liste vide : l'ancien cas reste couvert
        boolean fallbackApplied = eligible.stream().noneMatch(ScoringEngine::publishesRequirement);

        // phase 2 + 3, puis classement : score decroissant, departage RANKING
        List<Scored> results = (fallbackApplied ? lightest(candidates, profile) : eligible).stream()
                .map(d -> score(d, profile))
                .sorted(RANKING)
                .limit(MAX_RESULTS)
                .toList();

        return new Recommendation(results, fallbackApplied);
    }

    // RG-01 : les trois distributions les plus legeres.
    //
    // attention : ce tri ne determine que la SELECTION, recommend() classe
    // ensuite les trois retenues par score, comme les autres. on montre
    // donc, parmi les plus accessibles, celle qui correspond le mieux au
    // profil. c'est au front d'afficher l'avertissement
    private static List<DistributionCandidate> lightest(List<DistributionCandidate> candidates, UserProfile profile) {

        // la ram, le stockage et la frequence sont des seuils que la machine
        // peut manquer de peu. l'architecture n'en est pas un : une
        // distribution 64 bits ne demarre jamais sur un processeur 32 bits.
        // le repli ne la propose donc pas
        List<DistributionCandidate> bootable = candidates.stream()
                .filter(d -> supportsArchitecture(d, profile))
                .toList();

        // catalogue sans aucune distribution 32 bits : RG-01 demande quand
        // meme une reponse, on garde alors tout le catalogue
        return (bootable.isEmpty() ? candidates : bootable).stream()
                .map(d -> score(d, profile))
                // une exigence absente est traitée comme la plus
                // permissive (0) : on ne peut pas reprocher à une
                // distro un seuil que l'éditeur n'annonce pas.
                // a ram egale (antiX et Arch Linux, 512 Mo), RANKING
                // departage : sans lui, l'ordre de la base deciderait
                .sorted(Comparator.comparingInt((Scored s) -> minRamOrZero(s.distribution()))
                        .thenComparing(RANKING))
                .limit(MAX_RESULTS)
                .map(Scored::distribution)
                .toList();
    }

    private static int minRamOrZero(DistributionCandidate d) {
        return d.minRamMb() == null ? 0 : d.minRamMb();
    }

    // classe utilitaire : constructeur prive pour qu'on ne puisse ni
    // l'instancier ni en heriter. 'final' sur la classe dit la meme chose
    private ScoringEngine() {
    }
}
