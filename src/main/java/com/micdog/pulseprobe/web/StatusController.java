
package com.micdog.pulseprobe.web;

import com.micdog.pulseprobe.model.CheckResult;
import com.micdog.pulseprobe.model.Monitor;
import com.micdog.pulseprobe.repo.CheckResultRepository;
import com.micdog.pulseprobe.repo.MonitorRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/status")
public class StatusController {

    private final MonitorRepository monitors;
    private final CheckResultRepository results;
    public StatusController(MonitorRepository m, CheckResultRepository r) { this.monitors = m; this.results = r; }

    @GetMapping(value="/{slug}", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> statusPage(@PathVariable String slug) {
        return monitors.findBySlug(slug).map(m -> {
            List<CheckResult> latest = results.findTop100ByMonitorOrderByCheckedAtDesc(m);
            StringBuilder sb = new StringBuilder();
            sb.append("<!doctype html><html><head><meta charset='utf-8'><title>Status - ").append(escape(m.getName())).append("</title>");
            sb.append("<style>body{font-family:Arial,Helvetica,sans-serif;margin:2rem;} .up{color:green} .down{color:#b00} table{border-collapse:collapse} td,th{border:1px solid #ccc;padding:6px;}</style>");
            sb.append("</head><body>");
            sb.append("<h1>Status: ").append(escape(m.getName())).append("</h1>");
            sb.append("<p>URL: ").append(escape(m.getUrl())).append("</p>");
            sb.append("<table><tr><th>Quando</th><th>UP</th><th>Status</th><th>Latência (ms)</th><th>Erro</th></tr>");
            DateTimeFormatter fmt = DateTimeFormatter.ISO_INSTANT;
            for (CheckResult r : latest) {
                sb.append("<tr>");
                sb.append("<td>").append(fmt.format(r.getCheckedAt())).append("</td>");
                sb.append("<td class='").append(r.isUp()?"up":"down").append("'>").append(r.isUp()?"UP":"DOWN").append("</td>");
                sb.append("<td>").append(r.getStatusCode()==null?"":r.getStatusCode()).append("</td>");
                sb.append("<td>").append(Long.toString(r.getLatencyMs())).append("</td>");
                sb.append("<td>").append(escape(r.getError()==null? "": r.getError())).append("</td>");
                sb.append("</tr>");
            }
            sb.append("</table></body></html>");
            return ResponseEntity.ok(sb.toString());
        }).orElse(ResponseEntity.notFound().build());
    }

    private static String escape(String s) {
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
