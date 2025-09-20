
package com.micdog.pulseprobe.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="check_results", indexes = { @Index(name="idx_monitor_time", columnList="monitor_id,checkedAt") })
public class CheckResult {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Monitor monitor;

    private Instant checkedAt = Instant.now();
    private Integer statusCode;
    private long latencyMs;
    private boolean up;
    @Lob
    private String error;

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Monitor getMonitor() { return monitor; }
    public void setMonitor(Monitor monitor) { this.monitor = monitor; }
    public Instant getCheckedAt() { return checkedAt; }
    public void setCheckedAt(Instant checkedAt) { this.checkedAt = checkedAt; }
    public Integer getStatusCode() { return statusCode; }
    public void setStatusCode(Integer statusCode) { this.statusCode = statusCode; }
    public long getLatencyMs() { return latencyMs; }
    public void setLatencyMs(long latencyMs) { this.latencyMs = latencyMs; }
    public boolean isUp() { return up; }
    public void setUp(boolean up) { this.up = up; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
