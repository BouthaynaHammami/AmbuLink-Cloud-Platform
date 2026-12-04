package com.ambulink.service;

import com.ambulink.dto.AmbulanceRequest;
import com.ambulink.dto.AmbulanceResponse;
import com.ambulink.entity.Ambulance;
import com.ambulink.entity.AmbulanceStatus;
import com.ambulink.repository.AmbulanceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class AmbulanceService {

    private final AmbulanceRepository ambulanceRepository;

    public AmbulanceService(AmbulanceRepository ambulanceRepository) {
        this.ambulanceRepository = ambulanceRepository;
    }

    public AmbulanceResponse create(AmbulanceRequest request) {
        ensureCodeIsAvailable(request.code(), null);
        Ambulance ambulance = new Ambulance(
                request.code(),
                request.city(),
                request.status(),
                request.latitude(),
                request.longitude()
        );
        return AmbulanceResponse.from(ambulanceRepository.save(ambulance));
    }

    @Transactional(readOnly = true)
    public Page<AmbulanceResponse> findAll(Pageable pageable) {
        return ambulanceRepository.findAll(pageable).map(AmbulanceResponse::from);
    }

    @Transactional(readOnly = true)
    public AmbulanceResponse findById(Long id) {
        return AmbulanceResponse.from(findAmbulance(id));
    }

    public AmbulanceResponse update(Long id, AmbulanceRequest request) {
        Ambulance ambulance = findAmbulance(id);
        ensureCodeIsAvailable(request.code(), id);
        ambulance.setCode(request.code());
        ambulance.setCity(request.city());
        ambulance.setStatus(request.status());
        ambulance.setLatitude(request.latitude());
        ambulance.setLongitude(request.longitude());
        return AmbulanceResponse.from(ambulanceRepository.save(ambulance));
    }

    public void delete(Long id) {
        ambulanceRepository.delete(findAmbulance(id));
    }

    @Transactional(readOnly = true)
    public List<AmbulanceResponse> findByCity(String city) {
        return ambulanceRepository.findAllByCityIgnoreCase(city)
                .stream()
                .map(AmbulanceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AmbulanceResponse> findByStatus(AmbulanceStatus status) {
        return ambulanceRepository.findAllByStatus(status)
                .stream()
                .map(AmbulanceResponse::from)
                .toList();
    }

    private Ambulance findAmbulance(Long id) {
        return ambulanceRepository.findById(id).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Ambulance with id " + id + " was not found"
        ));
    }

    private void ensureCodeIsAvailable(String code, Long excludedId) {
        boolean alreadyUsed = excludedId == null
                ? ambulanceRepository.existsByCode(code)
                : ambulanceRepository.existsByCodeAndIdNot(code, excludedId);
        if (alreadyUsed) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ambulance code '" + code + "' is already in use");
        }
    }
}
