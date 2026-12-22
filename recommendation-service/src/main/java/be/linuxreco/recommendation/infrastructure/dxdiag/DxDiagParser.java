package be.linuxreco.recommendation.infrastructure.dxdiag;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// extrait le materiel d'un rapport DxDiag (F2, tache #79).
//
// le rapport est une suite de lignes "Etiquette: valeur". on le lit ligne
// par ligne, on garde les quelques etiquettes utiles, puis une petite
// expression reguliere lit chaque valeur (cahier §7.2).
//
// les etiquettes sont en anglais meme sur un windows en francais ; seul le
// nom du systeme est traduit ("Windows 11 Professionnel 64-bit").
//
// java pur, sans spring : une fonction, meme entree, meme sortie. range
// dans infrastructure et non dans domain : DxDiag est un format EXTERIEUR,
// le moteur n'a pas a savoir qu'il existe (§5.3).
//
// securite : le texte n'est ni conserve ni journalise (RG-04). chaque
// repetition des expressions est bornee ({1,7}) : pas de nombre trop grand
// pour un int, ni de recherche qui s'emballe sur un texte piege
public final class DxDiagParser {

    // "Memory: 16384MB RAM"
    private static final Pattern MEMORY = Pattern.compile("^(\\d{1,7}) ?MB");

    // "Total Space: 475.7 GB" : seule la partie entiere sert, comme
    // l'explorateur de fichiers, qui affiche 475 Go
    private static final Pattern TOTAL_SPACE = Pattern.compile("^(\\d{1,7})(?:[.,]\\d{1,3})? ?GB");

    // "..., ~2.3GHz" ou, sur de vieilles machines, "~800MHz"
    private static final Pattern FREQUENCY =
            Pattern.compile("~(\\d{1,5}(?:[.,]\\d{1,3})?) ?([GM])Hz");

    // "(16 CPUs)" : des processeurs LOGIQUES
    private static final Pattern LOGICAL_CPUS = Pattern.compile("\\((\\d{1,3}) CPUs?\\)");

    // "AMD Ryzen 7 5700X 8-Core Processor" : les vrais coeurs, quand le nom
    // commercial les donne (AMD surtout)
    private static final Pattern PHYSICAL_CORES = Pattern.compile("\\b(\\d{1,3})-Core\\b");

    // "64-bit" en anglais, "64 bits" sur certains windows en francais
    private static final Pattern WINDOWS_BITS = Pattern.compile("\\b(32|64)[- \u00A0]bits?\\b");

    private DxDiagParser() {
    }

    public static DetectedHardware parse(String report) {

        // premiere valeur rencontree pour chaque etiquette unique
        Map<String, String> values = new HashMap<>();
        // plusieurs cartes possibles : un portable a souvent une puce intel
        // ET une carte nvidia
        List<String> cards = new ArrayList<>();
        String currentDrive = "";

        for (String line : report.lines().toList()) {
            int colon = line.indexOf(':');
            if (colon < 0) continue;

            String label = line.substring(0, colon).strip();
            String value = line.substring(colon + 1).strip();

            switch (label) {
                case "Operating System", "Processor", "Memory" -> values.putIfAbsent(label, value);
                case "Card name" -> cards.add(value.toLowerCase(Locale.ROOT));
                case "Drive" -> currentDrive = value;
                // la taille appartient au dernier "Drive:" lu. on ne garde
                // que C:, le disque dont parle l'aide du formulaire (#197)
                case "Total Space" -> {
                    if (currentDrive.equalsIgnoreCase("C:")) values.putIfAbsent(label, value);
                }
                default -> { }   // tout le reste du rapport est ignore
            }
        }

        String processor = values.getOrDefault("Processor", "");
        Integer physicalCores = firstInt(PHYSICAL_CORES, processor);
        Integer logicalCpus = firstInt(LOGICAL_CPUS, processor);

        return new DetectedHardware(
                firstInt(MEMORY, values.getOrDefault("Memory", "")),
                firstInt(TOTAL_SPACE, values.getOrDefault("Total Space", "")),
                frequencyMhz(processor),
                physicalCores != null ? physicalCores : logicalCpus,
                physicalCores == null && logicalCpus != null,
                is32bitOnly(values.getOrDefault("Operating System", "")),
                hasProprietaryGpu(cards));
    }

    private static Integer firstInt(Pattern pattern, String value) {
        Matcher m = pattern.matcher(value);
        return m.find() ? Integer.valueOf(m.group(1)) : null;
    }

    private static Integer frequencyMhz(String processor) {
        Matcher m = FREQUENCY.matcher(processor);
        if (!m.find()) return null;

        double value = Double.parseDouble(m.group(1).replace(',', '.'));
        // round et non un simple (int) : 2.3 * 1000 peut donner 2299,99...
        return (int) Math.round(m.group(2).equals("G") ? value * 1000 : value);
    }

    // DxDiag decrit WINDOWS, pas le processeur. un windows 64 bits prouve un
    // processeur 64 bits. un windows 32 bits ne prouve rien : il s'installe
    // aussi sur un processeur 64 bits. dans ce cas on ne tranche pas
    private static Boolean is32bitOnly(String operatingSystem) {
        Integer bits = firstInt(WINDOWS_BITS, operatingSystem);
        return bits != null && bits == 64 ? Boolean.FALSE : null;
    }

    private static Boolean hasProprietaryGpu(List<String> cards) {
        if (cards.stream().anyMatch(c -> c.contains("nvidia"))) return true;

        // "Microsoft Basic Display Adapter" : windows n'a pas le pilote de la
        // carte et cache son vrai nom. ce peut etre une nvidia
        if (cards.isEmpty() || cards.stream().anyMatch(c -> c.contains("microsoft"))) return null;

        return false;
    }
}
