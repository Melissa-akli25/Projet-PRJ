package fr.miageconnect.backend.gravite.adapters;

import fr.miageconnect.backend.entity.Signalement;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GraviteJpaRepository extends Repository<Signalement, Long> {

	@Query("""
			select new fr.miageconnect.backend.gravite.adapters.LigneSignalement(
			    e.id, s.datePublication, count(c.id))
			from Signalement s
			join s.auteur e
			join e.formation f
			left join SignalementConfirmation c
			    on c.signalement = s and c.dateRetrait is null
			where s.statut = fr.miageconnect.backend.entity.StatutSignalement.PUBLIE
			  and s.datePublication is not null
			  and f.universite.id = :universiteId
			group by s.id, e.id, s.datePublication
			""")
	List<LigneSignalement> lignesPubliees(@Param("universiteId") Long universiteId);

	@Query("select count(u) from Universite u where u.id = :universiteId")
	long compterUniversites(@Param("universiteId") Long universiteId);
}