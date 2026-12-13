package be.linuxreco.catalog.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * verifie que l'architecture hexagonale du §5.3 tient, a chaque build.
 *
 * un test ordinaire verifie ce que le code FAIT. celui-ci verifie ce
 * qu'il n'a PAS le droit de faire : archunit lit les classes compilees
 * et inspecte leurs dependances, sans rien executer.
 *
 * le cahier des charges enonce trois regles non negociables au §5.3.
 * sans ce test, elles reposent sur la vigilance de deux etudiants
 * pendant plusieurs mois. avec lui, les enfreindre casse le build.
 *
 * les trois regles sont couvertes ici. la regle 2 - entites jpa et
 * documents mongo doivent rester des classes distinctes - l'est depuis
 * l'arrivee de l'adaptateur mongo (#136) : chaque adaptateur ignore
 * l'autre, donc aucun ne peut reutiliser les classes de son voisin.
 */
@AnalyzeClasses(
        packages = "be.linuxreco.catalog",
        // on analyse le code de production, pas les tests : une classe
        // de test a parfaitement le droit de parler de jpa
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureHexagonaleTest {

    /**
     * regle 1 du §5.3 : aucune classe du domaine ne porte d'annotation
     * de persistance.
     *
     * c'est la regle que demande la tache #31. on interdit les trois
     * familles d'un coup : jpa, spring data, et hibernate directement.
     */
    @ArchTest
    static final ArchRule le_domaine_ignore_la_persistance =
            noClasses()
                    .that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "jakarta.persistence..",
                            "org.springframework.data..",
                            "org.hibernate.."
                    )
                    .because("le domaine doit pouvoir vivre sans base de donnees : "
                            + "c'est ce qui rend la bascule mysql / mongo possible (§5.3)");

    /**
     * version plus stricte : le domaine ignore spring en entier.
     *
     * va au-dela de ce que demande la tache. le cahier des charges dit
     * "classes ordinaires, sans annotation", et le §5.1 ajoute que le
     * moteur metier est ecrit "sans aucune annotation de framework".
     *
     * si cette regle echoue pour une raison legitime, retirez-la plutot
     * que de la contourner - mais regardez d'abord ce qu'elle a trouve.
     */
    @ArchTest
    static final ArchRule le_domaine_ignore_spring =
            noClasses()
                    .that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAPackage("org.springframework..")
                    .because("le domaine est du java ordinaire : il doit se tester "
                            + "sans demarrer le moindre contexte applicatif");

    /**
     * corollaire de l'inversion de dependance (§5.3) : le domaine ne
     * connait pas l'infrastructure.
     *
     * c'est l'inversion de dependance elle-meme. l'adaptateur connait
     * l'interface du domaine ; le domaine ignore qui l'implemente.
     * si cette fleche s'inversait, l'architecture serait morte sans
     * que rien ne cesse de compiler.
     */
    @ArchTest
    static final ArchRule le_domaine_ignore_l_infrastructure =
            noClasses()
                    .that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
                    .because("la dependance va de l'infrastructure vers le domaine, "
                            + "jamais l'inverse (§5.3)");

    /**
     * regle 3 du §5.3 : le code metier ne reference jamais qu'une
     * interface de port.
     *
     * elle a le droit d'utiliser spring - DistributionService porte
     * l'annotation Service - mais pas de connaitre un adaptateur
     * concret.
     */
    @ArchTest
    static final ArchRule l_application_ignore_l_infrastructure =
            noClasses()
                    .that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAPackage("..infrastructure..")
                    .because("un service metier manipule des ports, pas des adaptateurs (§5.3)");

    /**
     * regle 2 du §5.3 : entites jpa et documents mongo sont des classes
     * distinctes, converties par leurs propres mappeurs.
     *
     * si l'adaptateur mongo reutilisait une entite jpa, il trainerait
     * ses annotations jakarta.persistence, et le profil mongo ne
     * demarrerait plus sans hibernate. la regle est posee dans les
     * deux sens, car le couplage casserait la bascule dans les deux cas
     */
    @ArchTest
    static final ArchRule mongo_ignore_jpa = noClasses()
            .that().resideInAPackage("..infrastructure.persistence.mongo..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure.persistence.jpa..")
            .because("les documents mongo sont des classes distinctes des entites jpa (§5.3)");

    @ArchTest
    static final ArchRule jpa_ignore_mongo = noClasses()
            .that().resideInAPackage("..infrastructure.persistence.jpa..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure.persistence.mongo..")
            .because("les entites jpa sont des classes distinctes des documents mongo (§5.3)");
}
