
package com.micdog.pulseprobe.web;

import com.micdog.pulseprobe.model.CheckResult;
import com.micdog.pulseprobe.model.Monitor;
import com.micdog.pulseprobe.repo.CheckResultRepository;
import com.micdog.pulseprobe.repo.MonitorRepository;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitors")
public class MonitorController {

    private final MonitorRepository monitors;
    private final CheckResultRepository results;
    public MonitorController(MonitorRepository m, CheckResultRepository r) { this.monitors = m; this.results = r; }

    @GetMapping
    public List<Monitor> list() { return monitors.findAll(); }

    @PostMapping
    public Monitor create(@Valid @RequestBody Monitor m) { return monitors.save(m); }

    @PutMapping("/{id}")
    public ResponseEntity<Monitor> update(@PathVariable Long id, @Valid @RequestBody Monitor patch) {
        return monitors.findById(id).map(m -> {
            m.setName(patch.getName());
            m.setSlug(patch.getSlug());
            m.setUrl(patch.getUrl());
            m.setIntervalSeconds(patch.getIntervalSeconds());
            m.setTimeoutMs(patch.getTimeoutMs());
            m.setExpectedStatus(patch.getExpectedStatus());
            m.setEnabled(patch.isEnabled());
            return ResponseEntity.ok(monitors.save(m));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return monitors.findById(id).map(m -> { monitors.delete(m); return ResponseEntity.noContent().build(); })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping(value="/{id}/results", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CheckResult>> results(@PathVariable Long id) {
        return monitors.findById(id).map(m -> ResponseEntity.ok(results.findTop100ByMonitorOrderByCheckedAtDesc(m)))
                .orElse(ResponseEntity.notFound().build());
    }
}
