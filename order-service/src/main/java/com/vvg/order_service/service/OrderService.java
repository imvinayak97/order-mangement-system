package com.vvg.order_service.service;

import com.vvg.order_service.client.ProductFeignClient;
import com.vvg.order_service.dto.request.OrderItemRequest;
import com.vvg.order_service.dto.request.OrderRequest;
import com.vvg.order_service.dto.response.OrderItemResponse;
import com.vvg.order_service.dto.response.OrderResponse;
import com.vvg.order_service.dto.response.ProductResponse;
import com.vvg.order_service.entity.Order;
import com.vvg.order_service.entity.OrderItem;
import com.vvg.order_service.enums.OrderStatus;
import com.vvg.order_service.exception.OrderNotFoundException;
import com.vvg.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {
    private final OrderRepository orderRepository;
    //private final ProductRestClient productRestClient;
    private final ProductFeignClient productFeignClient;
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = new Order();
        order.setUserId(request.userId());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;

        for(OrderItemRequest itemRequest: request.items()){
            ProductResponse product= productFeignClient.getProductById(itemRequest.productId());
            OrderItem item=new OrderItem();
            item.setProductId(itemRequest.productId());
            item.setQuantity(itemRequest.quantity());
//            item.setUnitPrice(itemRequest.unitPrice());
            BigDecimal unitPrice=product.price();
            item.setUnitPrice(unitPrice);
//            BigDecimal linetotal=itemRequest.unitPrice().multiply(BigDecimal.valueOf(itemRequest.quantity()));
            BigDecimal linetotal=unitPrice.multiply(BigDecimal.valueOf(itemRequest.quantity()));
            item.setLineTotal(linetotal);
            order.addItem(item);
            totalAmount=totalAmount.add(linetotal);
        }
        order.setTotalAmount(totalAmount);
        Order savedOrder=orderRepository.save(order);
        return mapToResponse(savedOrder);

    }

    public List<OrderResponse> getAllOrders(){
        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public OrderResponse getOrderById(Long id){
        Order order = orderRepository.findById(id)
                .orElseThrow(()->
                        new OrderNotFoundException("Order not found with ID: "+id));
        return mapToResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id,OrderStatus status){
        Order order = orderRepository.findById(id)
                .orElseThrow(()->
                        new OrderNotFoundException("Order not found with ID: "+id));
        order.setStatus(status);
        return mapToResponse(order);
    }

    private OrderResponse mapToResponse(Order order){
        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProductId(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getLineTotal()
                )).toList();
        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                itemResponses,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
