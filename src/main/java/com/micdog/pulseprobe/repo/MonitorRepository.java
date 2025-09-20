
package com.micdog.pulseprobe.repo;

import com.micdog.pulseprobe.model.Monitor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MonitorRepository extends JpaRepository<Monitor, Long> {
    Optional<Monitor> findBySlug(String slug);
}
