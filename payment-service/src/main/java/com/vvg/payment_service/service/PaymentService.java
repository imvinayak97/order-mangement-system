package com.vvg.payment_service.service;

import com.vvg.payment_service.dto.PaymentRequest;
import com.vvg.payment_service.dto.PaymentResponse;
import com.vvg.payment_service.entity.Payment;
import com.vvg.payment_service.enums.PaymentMethod;
import com.vvg.payment_service.enums.PaymentStatus;
import com.vvg.payment_service.exception.PaymentNotFoundException;
import com.vvg.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional
    public PaymentResponse createPayment(PaymentRequest request){

        Payment payment=new Payment();
        payment.setOrderId(request.orderId());
        payment.setUserId(request.userId());
        payment.setAmount(request.amount());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        Payment savedPayment=paymentRepository.save(payment);

        return mapToResponse(savedPayment);


    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id){
        Payment payment=paymentRepository.findById(id)
                .orElseThrow(()->new PaymentNotFoundException("Payment not found with ID: "+id));

        return mapToResponse(payment);
    }
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentByOrderId(Long orderId){

        return paymentRepository.findByOrderId(orderId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    private PaymentResponse mapToResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getUserId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getCreateAt()
        );
    }

}
