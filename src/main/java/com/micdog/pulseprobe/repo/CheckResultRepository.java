
package com.micdog.pulseprobe.repo;

import com.micdog.pulseprobe.model.CheckResult;
import com.micdog.pulseprobe.model.Monitor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CheckResultRepository extends JpaRepository<CheckResult, Long> {
    List<CheckResult> findTop100ByMonitorOrderByCheckedAtDesc(Monitor m);
}
