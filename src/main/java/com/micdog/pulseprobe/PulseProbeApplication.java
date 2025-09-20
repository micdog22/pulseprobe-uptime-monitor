
package com.micdog.pulseprobe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PulseProbeApplication {
    public static void main(String[] args) {
        SpringApplication.run(PulseProbeApplication.class, args);
    }
}
