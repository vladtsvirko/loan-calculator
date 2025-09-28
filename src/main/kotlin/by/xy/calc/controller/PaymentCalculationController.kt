package by.xy.calc.controller

import by.xy.calc.dto.*
import by.xy.calc.mapper.PaymentMapper
import by.xy.calc.service.PaymentCalculationService
import jakarta.validation.Valid
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = ["*"])
class PaymentCalculationController(
    private val paymentCalculationService: PaymentCalculationService
) {

    @Autowired
    private lateinit var paymentMapper: PaymentMapper

    @PostMapping("/calculate")
    fun calculatePayments(@Valid @RequestBody request: PaymentCalculationRequestDto): ResponseEntity<PaymentCalculationResponseDto> {
        // Convert DTO to domain model (includes additional principal payments)
        val domainRequest = paymentMapper.toDomain(request)
        
        // Use the service with complete domain model
        val domainResponse = paymentCalculationService.calculatePayments(domainRequest)
        
        // Convert domain response to DTO
        val response = paymentMapper.toDto(domainResponse)
        return ResponseEntity.ok(response)
    }
}