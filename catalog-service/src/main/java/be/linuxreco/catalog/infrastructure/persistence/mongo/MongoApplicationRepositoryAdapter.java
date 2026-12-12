package be.linuxreco.catalog.infrastructure.persistence.mongo;

import be.linuxreco.catalog.domain.model.Application;
import be.linuxreco.catalog.domain.port.ApplicationRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

// l'adaptateur mongodb des logiciels.
//
// jumeau de JpaApplicationRepositoryAdapter : meme port, memes trois
// methodes. la seule vraie difference est findAlternatives, ou
// l'auto-relation de mysql (une jointure sql) devient ici une liste
// d'identifiants a recharger (voir ApplicationDocument).
@Repository
@Profile("mongo")
public class MongoApplicationRepositoryAdapter implements ApplicationRepository {

    private final SpringDataMongoApplicationRepository repository;

    // injection par le constructeur, comme cote jpa : le champ peut
    // rester final, et un test peut fournir son propre depot
    public MongoApplicationRepositoryAdapter(SpringDataMongoApplicationRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Application> findAll() {
        // la traduction est deleguee a DocumentMapper : l'adaptateur
        // ne fait que relier le port a spring data
        return repository.findAll().stream()
                .map(DocumentMapper::toDomain)
                .toList();
    }

    // spring data rend un Optional<ApplicationDocument>, le port exige
    // un Optional<Application> : .map() traduit sans if, et un Optional
    // vide traverse tel quel
    @Override
    public Optional<Application> findById(Long id) {
        return repository.findById(id).map(DocumentMapper::toDomain);
    }

    // deux requetes, la ou jpa n'en fait qu'une avec sa jointure :
    //   1. lire le logiciel demande, pour obtenir ses alternativeIds
    //   2. charger ces logiciels en une fois avec findAllById
    // c'est le prix de "referencer plutot qu'embarquer", negligeable
    // sur un catalogue de cette taille.
    //
    // un logiciel inconnu rend une liste VIDE et non une exception :
    // c'est le comportement de la requete sql de l'adaptateur jpa, et
    // les deux adaptateurs doivent repondre a l'identique (#141)
    @Override
    public List<Application> findAlternatives(Long applicationId) {
        return repository.findById(applicationId)
                .map(doc -> repository.findAllById(doc.alternativeIds()))
                .orElse(List.of())
                .stream()
                .map(DocumentMapper::toDomain)
                .toList();
    }
}