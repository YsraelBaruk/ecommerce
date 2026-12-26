package com.buildrun.ecommerce.service;

import com.buildrun.ecommerce.controller.dto.CreateUserDto;
import com.buildrun.ecommerce.entity.BillingAddressEntity;
import com.buildrun.ecommerce.entity.UserEntity;
import com.buildrun.ecommerce.repository.BillingAddressRepository;
import com.buildrun.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BillingAddressRepository billingAddressRepository;

    public UserService(UserRepository userRepository, BillingAddressRepository billingAddressRepository) {
        this.userRepository = userRepository;
        this.billingAddressRepository = billingAddressRepository;
    }

    public UserEntity createUser(CreateUserDto dto){
        var bill = new BillingAddressEntity();
        bill.setAddress(dto.address());
        bill.setNumber(dto.number());
        bill.setComplement(dto.complement());
        var user = new UserEntity();
        user.setFullName(dto.fullName());
        user.setBillingAddressEntity(bill);
        return userRepository.save(user);
    }

    public Optional<UserEntity> findById(UUID userId) {
        return userRepository.findById(userId);
    }

    public boolean deleteById(UUID userId) {
        var user = userRepository.findById(userId);
        if (user.isPresent()) {
            userRepository.deleteById(userId);
        }
        return user.isPresent();
    }
}
