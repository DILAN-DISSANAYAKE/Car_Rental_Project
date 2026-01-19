package edu.icet.controller;

import edu.icet.model.dto.CustomerDTO;
import edu.icet.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CustomerController {

    final CustomerService customerService;

    @GetMapping("/search/{id}")
    public CustomerDTO getCustomer(@PathVariable("id") String id){
        return customerService.getCustomer(id);
    }
    @PostMapping("/add")
    public String addCustomer(@RequestBody CustomerDTO customerDTO){
        return customerService.addCustomer(customerDTO);
    }
    @GetMapping("/all")
    public List<CustomerDTO> getAllCustomers(){
        return customerService.getAllCustomers();
    }
    @GetMapping("/delete/{id}")
    public String deleteCustomer(@PathVariable("id") String id){
        return customerService.deleteCustomer(id);
    }
    @PostMapping("/update/{id}")
    public String updateCustomer(@PathVariable("id") String id,@RequestBody CustomerDTO customerDTO){
        return customerService.updateCustomer(id,customerDTO);
    }
}