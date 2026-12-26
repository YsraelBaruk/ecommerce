package com.buildrun.ecommerce.repository;

import com.buildrun.ecommerce.entity.BillingAddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingAddressRepository extends JpaRepository<BillingAddressEntity, Long> {
}
