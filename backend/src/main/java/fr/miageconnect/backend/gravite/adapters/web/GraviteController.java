package fr.miageconnect.backend.gravite.adapters.web;

import fr.miageconnect.backend.gravite.application.ServiceGravite;
import fr.miageconnect.backend.gravite.application.UniversiteIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/universites/{universiteId}/blocages")
public class GraviteController {

	private final ServiceGravite service;

	public GraviteController(ServiceGravite service) {
		this.service = service;
	}

	@GetMapping
	public List<BlocageDto> lister(@PathVariable long universiteId) {
		return service.evaluerUniversite(universiteId).stream().map(BlocageDto::depuis).toList();
	}

	@ExceptionHandler(UniversiteIntrouvableException.class)
	public ResponseEntity<Map<String, String>> universiteIntrouvable(UniversiteIntrouvableException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
	}
}