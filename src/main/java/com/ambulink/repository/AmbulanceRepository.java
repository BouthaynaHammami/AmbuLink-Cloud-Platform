package com.ambulink.repository;

import com.ambulink.entity.Ambulance;
import com.ambulink.entity.AmbulanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AmbulanceRepository extends JpaRepository<Ambulance, Long> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    List<Ambulance> findAllByCityIgnoreCase(String city);

    List<Ambulance> findAllByStatus(AmbulanceStatus status);
}
