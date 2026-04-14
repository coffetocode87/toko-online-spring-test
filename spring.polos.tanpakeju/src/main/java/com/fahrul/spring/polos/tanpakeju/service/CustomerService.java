package com.fahrul.spring.polos.tanpakeju.service;

import org.springframework.stereotype.Service;

import com.fahrul.spring.polos.tanpakeju.dto.CustomerRequest;
import com.fahrul.spring.polos.tanpakeju.exception.BadRequestException;
import com.fahrul.spring.polos.tanpakeju.model.Customer;
import com.fahrul.spring.polos.tanpakeju.repository.CustomerRepository;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow();
    }

    public Customer create(CustomerRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email customer sudah terdaftar");
        }
        return customerRepository.save(request);
    }
}
