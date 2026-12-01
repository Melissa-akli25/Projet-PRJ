package fr.miageconnect.backend.equivalence.adapters.web;

import fr.miageconnect.backend.equivalence.application.CreateSubject;
import fr.miageconnect.backend.equivalence.application.FindEquivalentSubjects;
import fr.miageconnect.backend.equivalence.application.SearchEquivalentSubjectsByText;
import fr.miageconnect.backend.equivalence.application.SubjectRepository;
import fr.miageconnect.backend.equivalence.application.SubjectWriter;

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

    @Bean
    public CreateSubject createSubject(SubjectWriter writer) {
        return new CreateSubject(writer);
    }
}