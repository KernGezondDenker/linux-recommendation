package be.linuxreco.catalog.infrastructure.persistence.mongo;

import be.linuxreco.catalog.domain.model.UseCase;
import be.linuxreco.catalog.domain.port.UseCaseRepository;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

// l'adaptateur mongodb des cas d'usage.
//
// jumeau de JpaUseCaseRepositoryAdapter, et c'est le but : meme port,
// meme forme, seule la technologie change. le service metier recoit
// l'un ou l'autre sans le savoir (§5.3, regle 3).
//
// @Profile("mongo") : la classe n'est instanciee que si le profil actif
// vaut "mongo". l'adaptateur jpa porte @Profile("mysql") : les deux ne
// coexistent jamais, et spring n'a jamais a choisir entre deux beans
// UseCaseRepository.
@Repository
@Profile("mongo")
public class MongoUseCaseRepositoryAdapter implements UseCaseRepository {

    private final SpringDataMongoUseCaseRepository repository;

    // injection par le constructeur, comme cote jpa : le champ peut
    // rester final, et un test peut fournir son propre depot
    public MongoUseCaseRepositoryAdapter(SpringDataMongoUseCaseRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<UseCase> findAll() {
        // la traduction est deleguee a DocumentMapper : l'adaptateur
        // ne fait que relier le port a spring data
        return repository.findAll().stream()
                .map(DocumentMapper::toDomain)
                .toList();
    }
}
