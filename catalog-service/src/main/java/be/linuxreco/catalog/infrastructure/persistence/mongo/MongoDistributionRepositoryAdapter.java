package be.linuxreco.catalog.infrastructure.persistence.mongo;

import be.linuxreco.catalog.domain.model.Distribution;
import be.linuxreco.catalog.domain.port.DistributionRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

// l'adaptateur mongodb des distributions. le second adaptateur du
// critere "base de donnees changeable sans impact sur l'application".
//
// il tient la meme promesse que JpaDistributionRepositoryAdapter, avec
// une technologie radicalement differente (§5.1) : le service metier,
// le controleur rest et le domaine n'ont pas bouge d'une ligne pour
// l'accueillir. c'est la preuve concrete de l'architecture hexagonale.
//
// nettement plus court que son jumeau jpa : les poids etant embarques
// dans le document, il n'y a ni requete d'association a ecrire ni
// regroupement par distribution a faire en java.
@Repository
@Profile("mongo")
public class MongoDistributionRepositoryAdapter implements DistributionRepository {

    private final SpringDataMongoDistributionRepository repository;

    // injection par le constructeur, comme cote jpa : le champ peut
    // rester final, et un test peut fournir son propre depot
    public MongoDistributionRepositoryAdapter(SpringDataMongoDistributionRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Distribution> findAll() {
        // la traduction est deleguee a DocumentMapper : l'adaptateur
        // ne fait que relier le port a spring data
        return repository.findAll().stream()
                .map(DocumentMapper::toDomain)
                .toList();
    }

    // meme mecanique que cote jpa : spring data rend un
    // Optional<DistributionDocument>, le port exige un
    // Optional<Distribution>. .map() traduit sans if, et un Optional
    // vide traverse tel quel jusqu'au controleur, qui en fera un 404
    @Override
    public Optional<Distribution> findById(Long id) {
        return repository.findById(id).map(DocumentMapper::toDomain);
    }
}
