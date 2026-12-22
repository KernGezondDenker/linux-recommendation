package be.linuxreco.catalog.domain.model;

import java.util.Map;

// une distribution linux, telle que le METIER la voit.

public record Distribution
(

        Long id,
        String name,
        String version,
        String description,
        // le site officiel, affiche par la fiche descriptive (F5).
        // peut etre null : la colonne est facultative depuis V1
        String websiteUrl,
        String desktopEnvironment,
        Integer minRamMb,
        Integer recommendedRamMb,
        Integer minStorageGb,
        Integer minCpuMhz,
        Integer minCpuCores,
        int difficultyLevel,
        boolean shipsProprietaryDrivers,
        boolean supports32bit,

        // vocation de legerete : un FAIT releve (grille §5.6), pas une
        // note. un boolean primitif et non Boolean : la colonne est NOT
        // NULL DEFAULT FALSE (V6), une distribution non relevee n'est
        // donc pas "inconnue" mais "pas legere"
        boolean isLightweight,
        Map<String, Integer> useCaseWeights
) 
{

    public Distribution 
    {

        if (name == null || name.isBlank()) 
        {
            throw new IllegalArgumentException("le nom est obligatoire");
        }

        // on se protège de nos propres donnees de seed: une faute de
        // frappe dans le sql serait attrapée au démarrage et pas trois
        // semaines plus tard
        if (difficultyLevel < 1 || difficultyLevel > 5) 
        {
            throw new IllegalArgumentException("la difficulte doit etre entre 1 et 5, recu : " + difficultyLevel);
        }

        // copie défensive : sans ca, l'appelant garderait une reference
        // vers la map et pourrait la modifier apres coup, ce qui casserait
        // l'immuabilite du record
        useCaseWeights = Map.copyOf(useCaseWeights);
    }
}
