package com.example.SpringBatchPractice.config;

import com.example.SpringBatchPractice.entity.Customers;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class CustomerProcessor implements ItemProcessor<Customers, Customers> {

    @Override
    public Customers process(Customers customer) throws Exception {
        // You can modify or filter data here before saving to DB.
        // For example, uppercase first name:
        customer.setFirstName(customer.getFirstName().toUpperCase());

        // Return the customer (if you return null, it will skip writing that record)
        return customer;
    }
}