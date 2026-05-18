package edu.icet.controller;

import edu.icet.model.dto.PaymentDTO;
import edu.icet.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/deposit")
    public PaymentDTO paySecurityDeposit(@RequestBody PaymentDTO paymentDTO) {
        return paymentService.paySecurityDeposit(paymentDTO);
    }

    @PostMapping("/balance")
    public PaymentDTO payBalance(@RequestBody PaymentDTO paymentDTO) {
        return paymentService.payBalance(paymentDTO);
    }
}
