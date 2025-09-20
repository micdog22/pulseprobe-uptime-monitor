
package com.micdog.pulseprobe.service;

import com.micdog.pulseprobe.model.CheckResult;
import com.micdog.pulseprobe.model.Monitor;
import com.micdog.pulseprobe.repo.CheckResultRepository;
import com.micdog.pulseprobe.repo.MonitorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.Executors;

@Service
public class CheckService {
    private static final Logger log = LoggerFactory.getLogger(CheckService.class);
    private final MonitorRepository monitors;
    private final CheckResultRepository results;
    private final JavaMailSender mailSender;
    private final HttpClient http;

    public CheckService(MonitorRepository monitors, CheckResultRepository results, JavaMailSender mailSender) {
        this.monitors = monitors;
        this.results = results;
        this.mailSender = mailSender;
        this.http = HttpClient.newBuilder()
                .executor(Executors.newFixedThreadPool(8))
                .version(HttpClient.Version.HTTP_2)
                .build();
    }

    @Scheduled(fixedDelay = 10000)
    public void tick() {
        List<Monitor> list = monitors.findAll();
        Instant now = Instant.now();
        for (Monitor m : list) {
            if (!m.isEnabled()) continue;
            Instant last = m.getLastCheckedAt();
            if (last == null || last.plusSeconds(Math.max(10, m.getIntervalSeconds())).isBefore(now)) {
                runCheck(m);
                m.setLastCheckedAt(now);
                monitors.save(m);
            }
        }
    }

    public void runCheck(Monitor m) {
        CheckResult r = new CheckResult();
        r.setMonitor(m);
        Instant t0 = Instant.now();
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(m.getUrl()))
                    .timeout(Duration.ofMillis(Math.max(500, m.getTimeoutMs())))
                    .GET()
                    .build();
            HttpResponse<Void> resp = http.send(req, HttpResponse.BodyHandlers.discarding());
            long dt = Duration.between(t0, Instant.now()).toMillis();
            r.setLatencyMs(dt);
            r.setStatusCode(resp.statusCode());
            boolean ok = m.getExpectedStatus() == null || resp.statusCode() == m.getExpectedStatus();
            r.setUp(ok);
            if (!ok) {
                r.setError("Unexpected status: " + resp.statusCode());
                alert(m, "Monitor down", "Unexpected status: " + resp.statusCode());
            }
        } catch (Exception e) {
            long dt = Duration.between(t0, Instant.now()).toMillis();
            r.setLatencyMs(dt);
            r.setUp(false);
            r.setError(e.getClass().getSimpleName() + ": " + e.getMessage());
            alert(m, "Monitor error", r.getError());
        }
        results.save(r);
        log.info("Check {} up={} status={} latency={}ms", m.getSlug(), r.isUp(), r.getStatusCode(), r.getLatencyMs());
    }

    private void alert(Monitor m, String subject, String body) {
        try {
            if (mailSender == null) return; // no bean or not configured
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, true);
            // configure recipients via properties or environment in a real deployment
            // here we just log; sending requires spring.mail.* configured and a recipient
            log.warn("ALERT {}: {} - {}", m.getSlug(), subject, body);
        } catch (Exception e) {
            log.warn("alert failed: {}", e.toString());
        }
    }
}
