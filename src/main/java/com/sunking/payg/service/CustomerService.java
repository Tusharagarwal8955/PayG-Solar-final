package com.sunking.payg.service;

import com.sunking.payg.domain.Customer;
import com.sunking.payg.dto.ApiMapper;
import com.sunking.payg.dto.request.CreateCustomerRequest;
import com.sunking.payg.dto.response.CustomerResponse;
import com.sunking.payg.dto.response.PageResponse;
import com.sunking.payg.exception.ResourceNotFoundException;
import com.sunking.payg.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {

        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {

        Customer customer = Customer.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phone(request.phone())
                .build();
        Customer saved = customerRepository.save(customer);
        return ApiMapper.toCustomer(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
        return ApiMapper.toCustomer(customer);
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> list(Pageable pageable) {

        Page<Customer> page = customerRepository.findAll(pageable);
        return ApiMapper.toPage(page, ApiMapper::toCustomer);
    }

}
