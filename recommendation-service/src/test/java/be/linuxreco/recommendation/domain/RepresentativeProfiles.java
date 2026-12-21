package be.linuxreco.recommendation.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

// les vingt profils de l'analyse de sensibilite (NF-06, us #113).
//
// le tableau de reference, avec la justification de chaque profil, est
// dans docs/mesures/nf-06.md (tache #114). les identifiants P01 a P20
// sont les memes des deux cotes : modifier un profil ici demande de
// modifier le document, et de refaire l'analyse
final class RepresentativeProfiles {

    // LinkedHashMap : le rapport garde l'ordre P01, P02... Map.of ne
    // garantit aucun ordre
    static final Map<String, UserProfile> ALL = new LinkedHashMap<>();

    static {
        // niveau 1
        ALL.put("P01", current(false, 1, false, "OFFICE"));
        ALL.put("P02", current(true, 1, false, "OFFICE"));
        ALL.put("P03", modest(1, false, "OFFICE", "EDUCATION"));
        ALL.put("P04", new UserProfile(2048, 120, 1600, 2, false, false, 1, Set.of("OFFICE"), true));
        ALL.put("P05", new UserProfile(1024, 80, 1600, 1, true, false, 1, Set.of("OFFICE"), true));
        ALL.put("P06", new UserProfile(8192, 512, 2400, 4, false, false, 1,
                Set.of("OFFICE", "GAMING", "CREATIVE", "DEVELOPMENT", "EDUCATION"), false));

        // niveau 2 (P07 et P08 : l'exemple du cahier, §2.3)
        ALL.put("P07", current(true, 2, false, "OFFICE", "CREATIVE"));
        ALL.put("P08", current(true, 2, true, "OFFICE", "CREATIVE"));
        ALL.put("P09", new UserProfile(16384, 1000, 3500, 8, false, true, 2, Set.of("GAMING"), false));
        ALL.put("P10", new UserProfile(16384, 512, 3500, 6, false, false, 2, Set.of("OFFICE", "GAMING"), false));
        ALL.put("P11", current(false, 2, false, "OFFICE", "DEVELOPMENT", "EDUCATION"));
        ALL.put("P12", current(false, 2, false, "EDUCATION"));
        ALL.put("P13", powerful(true, 2, "CREATIVE"));

        // niveau 3 (P14 : l'exemple du cahier au niveau 3)
        ALL.put("P14", current(true, 3, false, "OFFICE", "CREATIVE"));
        ALL.put("P15", new UserProfile(16384, 512, 2800, 8, false, false, 3, Set.of("DEVELOPMENT"), false));
        ALL.put("P16", powerful(true, 3, "GAMING"));
        ALL.put("P17", modest(3, true, "OFFICE", "DEVELOPMENT"));

        // niveaux 4 et 5
        ALL.put("P18", powerful(true, 4, "GAMING", "DEVELOPMENT"));
        ALL.put("P19", powerful(false, 4, "CREATIVE", "DEVELOPMENT"));
        ALL.put("P20", new UserProfile(16384, 512, 2800, 8, false, false, 5, Set.of("DEVELOPMENT"), false));
    }

    // les trois machines qui servent a plusieurs profils. les autres sont
    // ecrites en entier ci-dessus

    private static UserProfile current(boolean nvidia, int level, boolean light, String... useCases) {
        return new UserProfile(8192, 256, 2400, 4, false, nvidia, level, Set.of(useCases), light);
    }

    private static UserProfile modest(int level, boolean light, String... useCases) {
        return new UserProfile(4096, 128, 2000, 2, false, false, level, Set.of(useCases), light);
    }

    private static UserProfile powerful(boolean nvidia, int level, String... useCases) {
        return new UserProfile(32768, 1000, 3500, 8, false, nvidia, level, Set.of(useCases), false);
    }

    private RepresentativeProfiles() {
    }
}
