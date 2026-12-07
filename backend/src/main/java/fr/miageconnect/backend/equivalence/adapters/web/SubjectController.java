package fr.miageconnect.backend.equivalence.adapters.web;

import fr.miageconnect.backend.equivalence.application.CreateSubject;
import fr.miageconnect.backend.equivalence.application.SubjectRepository;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/subjects")
public class SubjectController {

    private final CreateSubject createSubject;
    private final SubjectRepository subjectRepository;

    public SubjectController(CreateSubject createSubject, SubjectRepository subjectRepository) {
        this.createSubject = createSubject;
        this.subjectRepository = subjectRepository;
    }

    @GetMapping
    public List<SubjectResponse> list() {
        return subjectRepository.findAll().stream()
                .map(SubjectResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubjectResponse create(@Valid @RequestBody CreateSubjectRequest request) {
        return SubjectResponse.from(createSubject.execute(
                request.title(),
                request.content(),
                request.ects(),
                request.universityId()));
    }
}
