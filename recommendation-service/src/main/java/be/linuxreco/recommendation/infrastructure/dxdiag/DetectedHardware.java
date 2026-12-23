package be.linuxreco.recommendation.infrastructure.dxdiag;

// ce que le parseur a reconnu dans un rapport DxDiag (us #78).
//
// les noms sont ceux du formulaire et de RecommendationController.Request :
// le front recopie chaque valeur dans le champ du meme nom.
//
// null = "le rapport ne permet pas de le dire", jamais 0 ni false : une
// valeur inventee fausserait le classement sans que personne ne le voie.
// le front laisse alors le champ tel quel et demande de le verifier.
//
// RG-04 : aucun champ ne porte le texte du rapport
public record DetectedHardware(

        Integer ramMb,
        Integer storageGb,
        Integer cpuMhz,
        Integer cpuCores,
        // true : cpuCores compte les processeurs LOGIQUES, souvent le double
        // des coeurs. DxDiag ne donne pas mieux pour un processeur intel
        boolean cpuCoresAreLogical,
        Boolean is32bitOnly,
        Boolean hasProprietaryGpu
) {
    // rien de reconnu : le texte n'est sans doute pas un rapport DxDiag.
    // "nothingFound" et non "isEmpty" : jackson publierait un isEmpty()
    // comme une cle "empty" dans la reponse json
    public boolean nothingFound() {
        return ramMb == null && storageGb == null && cpuMhz == null
                && cpuCores == null && is32bitOnly == null && hasProprietaryGpu == null;
    }
}
