package by.xy.calc.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

@RestController
@RequestMapping("/actuator")
class HealthController {

    @GetMapping("/health")
    fun health(): ResponseEntity<Map<String, Any>> {
        val healthStatus = mapOf(
            "status" to "UP",
            "timestamp" to LocalDateTime.now(),
            "service" to "credit-calculator",
            "version" to "0.0.1-SNAPSHOT"
        )
        return ResponseEntity.ok(healthStatus)
    }
}
