package fr.miageconnect.backend.equivalence.adapters.web;

import fr.miageconnect.backend.equivalence.application.FindEquivalentSubjects;
import fr.miageconnect.backend.equivalence.application.SearchEquivalentSubjectsByText;
import fr.miageconnect.backend.equivalence.application.SubjectRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EquivalenceConfig {

    @Bean
    public FindEquivalentSubjects findEquivalentSubjects(SubjectRepository repository) {
        return new FindEquivalentSubjects(repository);
    }

    @Bean
    public SearchEquivalentSubjectsByText searchEquivalentSubjectsByText(SubjectRepository repository) {
        return new SearchEquivalentSubjectsByText(repository);
    }
}