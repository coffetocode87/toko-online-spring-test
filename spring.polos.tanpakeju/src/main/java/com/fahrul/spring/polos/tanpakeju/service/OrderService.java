package com.fahrul.spring.polos.tanpakeju.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fahrul.spring.polos.tanpakeju.dto.OrderItemRequest;
import com.fahrul.spring.polos.tanpakeju.dto.OrderRequest;
import com.fahrul.spring.polos.tanpakeju.exception.BadRequestException;
import com.fahrul.spring.polos.tanpakeju.model.Customer;
import com.fahrul.spring.polos.tanpakeju.model.CustomerOrder;
import com.fahrul.spring.polos.tanpakeju.model.Product;
import com.fahrul.spring.polos.tanpakeju.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository,
                        CustomerService customerService,
                        ProductService productService) {
        this.orderRepository = orderRepository;
        this.customerService = customerService;
        this.productService = productService;
    }

    public List<CustomerOrder> getAll() {
        return orderRepository.findAll();
    }

    @Transactional
    public CustomerOrder create(OrderRequest request) {
        Customer customer = customerService.getById(request.customerId());
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.items()) {
            Product product = productService.getById(itemRequest.productId());
            if (product.stock() < itemRequest.quantity()) {
                throw new BadRequestException("Stok produk " + product.name() + " tidak mencukupi");
            }
            totalAmount = totalAmount.add(product.price().multiply(BigDecimal.valueOf(itemRequest.quantity())));
        }

        Long orderId = orderRepository.insertOrder(customer.id(), totalAmount, "NEW", request.notes());

        for (OrderItemRequest itemRequest : request.items()) {
            Product product = productService.getById(itemRequest.productId());
            BigDecimal subTotal = product.price().multiply(BigDecimal.valueOf(itemRequest.quantity()));
            orderRepository.insertOrderItem(orderId, product.id(), itemRequest.quantity(), product.price(), subTotal);
            productService.updateStock(product.id(), product.stock() - itemRequest.quantity());
        }

        return orderRepository.findById(orderId);
    }
}
