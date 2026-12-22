package be.linuxreco.catalog.application;

// la session designe une distribution absente du catalogue. c'est une
// faute de l'appelant : GestionnaireErreurs la traduit en 422
public class UnknownDistributionException extends RuntimeException {

    public UnknownDistributionException(Long id) {
        super("distribution inconnue : " + id);
    }
}
