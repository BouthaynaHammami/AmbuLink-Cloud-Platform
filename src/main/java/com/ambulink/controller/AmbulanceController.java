package com.ambulink.controller;

import com.ambulink.dto.AmbulanceRequest;
import com.ambulink.dto.AmbulanceResponse;
import com.ambulink.entity.AmbulanceStatus;
import com.ambulink.service.AmbulanceService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.data.domain.Sort.Direction.ASC;

@RestController
@RequestMapping("/api/ambulances")
public class AmbulanceController {

    private final AmbulanceService ambulanceService;

    public AmbulanceController(AmbulanceService ambulanceService) {
        this.ambulanceService = ambulanceService;
    }

    @PostMapping
    public ResponseEntity<AmbulanceResponse> create(@Valid @RequestBody AmbulanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ambulanceService.create(request));
    }

    @GetMapping
    public Page<AmbulanceResponse> findAll(
            @ParameterObject
            @PageableDefault(size = 20, sort = "id", direction = ASC) Pageable pageable
    ) {
        return ambulanceService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public AmbulanceResponse findById(@PathVariable Long id) {
        return ambulanceService.findById(id);
    }

    @PutMapping("/{id}")
    public AmbulanceResponse update(
            @PathVariable Long id,
            @Valid @RequestBody AmbulanceRequest request
    ) {
        return ambulanceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ambulanceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/city/{city}")
    public List<AmbulanceResponse> findByCity(@PathVariable String city) {
        return ambulanceService.findByCity(city);
    }

    @GetMapping("/status/{status}")
    public List<AmbulanceResponse> findByStatus(@PathVariable AmbulanceStatus status) {
        return ambulanceService.findByStatus(status);
    }
}
