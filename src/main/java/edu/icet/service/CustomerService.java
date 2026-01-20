package edu.icet.service;

import edu.icet.model.dto.CustomerDTO;
import edu.icet.model.entity.Customer;
import edu.icet.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    final CustomerRepository customerRepository;
    final ModelMapper modelMapper;

    public CustomerDTO getCustomer(String id) {
        return customerRepository.findById(id)
                .map(customer-> modelMapper.map(customer,CustomerDTO.class))
                .orElse(null);
    }

    public String addCustomer(CustomerDTO customerDTO) {
        Customer customer=modelMapper.map(customerDTO, Customer.class);
        customer.setCustomerId(genIdNumber());
        customerRepository.save(customer);
        return "done";
    }
    public String genIdNumber(){
        List<Customer> customerList=customerRepository.findAll();
        String genId="C001";
        int idIndex=2;
        for (Customer customer:customerList){
            if (customer.getCustomerId().equals(genId)){
                genId=String.format("C%03d",idIndex);
                idIndex++;
            }else{
                break;
            }
        }
        return genId;
    }

    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(customer -> modelMapper.map(customer, CustomerDTO.class))
                .toList();
    }

    public String deleteCustomer(String id) {

        if (getCustomer(id)!=null) {
            customerRepository.deleteById(id);
            return "done";
        }else{
            return "Customer doesn't exist..!";
        }
    }

    public String updateCustomer(String id,CustomerDTO customerDTO) {
        if (getCustomer(id)!=null){
            Customer customer = modelMapper.map(customerDTO, Customer.class);
            customer.setCustomerId(id);
            customerRepository.save(customer);
            return "done";
        }
        return "Customer doesn't Exist..!";
    }
}