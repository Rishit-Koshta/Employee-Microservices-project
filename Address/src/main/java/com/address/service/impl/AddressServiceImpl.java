package com.address.service.impl;

import com.address.client.EmployeeClient;

import com.address.model.dto.AddressRequestDto;

import com.address.model.entity.Address;
import com.address.model.dto.AddressDto;
import com.address.model.dto.AddressRequest;
import com.address.repository.AddressRepository;
import com.address.service.AddressService;
import com.common_lib.exception.ResourceNotFoundException;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final ModelMapper modelMapper;
    private final EmployeeClient employeeClient;

    public AddressServiceImpl(AddressRepository addressRepository, ModelMapper modelMapper,EmployeeClient employeeClient){
        this.addressRepository = addressRepository;
        this.modelMapper = modelMapper;
        this.employeeClient = employeeClient;
    }

    Logger log = LoggerFactory.getLogger(AddressServiceImpl.class);

    @Value("${greeting}")
    private String greeting;

    @Value("${common.greeting}")
    private String commonGreeting;

    @Override
    public List<AddressDto> saveAddress(AddressRequest addressRequest) {
        // check if employee already exists

        employeeClient.getSingleEmployee(addressRequest.getEmpId());
//        if(employee == null){
//            throw new ResourceNotFoundException("Employee not found with id : " + addressRequest.getEmpId());
//        }

        List<Address> listTOSave = saveOrUpdateAddressRequest(addressRequest);
        listTOSave.forEach(address -> address.setCreatedAt(LocalDateTime.now()));
        List<Address> savedAddress = addressRepository.saveAll(listTOSave);
        return savedAddress.stream().map(address->modelMapper.map(address,AddressDto.class)).toList();
    }

    @Override
    public List<AddressDto> updateAddress(AddressRequest addressRequest) {
        // check if employee exists
        employeeClient.getSingleEmployee(addressRequest.getEmpId());

        List<Address> addressByEmpId = addressRepository.findAllByEmpId(addressRequest.getEmpId());
        if(addressByEmpId.isEmpty()) {
            log.info("No address found for employee id {}", addressRequest.getEmpId());
            log.info("Creating new address for employee id {}", addressRequest.getEmpId());
        }

            List<Address> listToUpdate = saveOrUpdateAddressRequest(addressRequest);

            List<Long> upcommingNonNullIds = listToUpdate.stream().map(Address::getId).filter(Objects::nonNull).toList();
            List<Long> existingIds = addressByEmpId.stream().map(Address::getId).toList();

            List<Long> isToDelete = existingIds.stream().filter(id -> !upcommingNonNullIds.contains(id)).toList();
            if(!isToDelete.isEmpty()){
                addressRepository.deleteAllById(isToDelete);
            }
            listToUpdate.forEach(address -> address.setUpdatedAt(LocalDateTime.now()));
            List<Address> updateAddress = addressRepository.saveAll(listToUpdate);
            return updateAddress.stream().map( address -> modelMapper.map(address,AddressDto.class)).toList();

    }

    @Override
    public AddressDto getSingleAddress(Long id) {
        Address address = addressRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Address not found with id : "+ id));
        return modelMapper.map(address,AddressDto.class);
    }

    @Override
    public List<AddressDto> getAllAddress() {



//        try{
//            Thread.sleep(6000);
//        }catch(InterruptedException e){
//            throw new RuntimeException(e);
//        }

        List<Address> all = addressRepository.findAll();
        if(all.isEmpty()){
            throw new ResourceNotFoundException("no address found");
        }
        return all.stream().map(address -> modelMapper.map(address, AddressDto.class)).toList();
    }

    @Override
    public void deleteAddress(Long id) {
        Address address = addressRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Address not found with id : "+ id));
        addressRepository.delete(address);
    }

    @Override
    public List<AddressDto> getAddressByEmpId(Long empId) {
        System.out.println("Greeting: " + greeting);
        System.out.println("Common Greeting: " + commonGreeting);

        List<Address> addressByEmpId = addressRepository.findAllByEmpId(empId);
        if(addressByEmpId.isEmpty()){
            throw new ResourceNotFoundException("No address found for employee id: " + empId);
        }
        return addressByEmpId.stream().map(address -> modelMapper.map(address, AddressDto.class)).toList();
    }

    private List<Address> saveOrUpdateAddressRequest(AddressRequest addressRequest){
        List<Address> listTOSave = new ArrayList<>();
        for(AddressRequestDto addressRequestDto : addressRequest.getAddressRequestDtoList()){
            Address address = new Address();
            address.setId(addressRequestDto.getId() != null ? addressRequestDto.getId() : null);
            address.setCity(addressRequestDto.getCity());
            address.setCountry(addressRequestDto.getCountry());
            address.setPinCode(addressRequestDto.getPinCode());
            address.setAddressType(addressRequestDto.getAddressType());
            address.setStreet(addressRequestDto.getStreet());
            address.setEmpId(addressRequest.getEmpId());
            listTOSave.add(address);
        }
        return listTOSave;
    }

}
