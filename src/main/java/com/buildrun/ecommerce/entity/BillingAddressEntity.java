package com.buildrun.ecommerce.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tb_billing_address")
public class BillingAddressEntity {
    @Id
    @Column(name = "billing_address_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long billingAddressId;

    @Column(name = "addess", nullable = false)
    private String address;

    @Column(name = "number", nullable = false)
    private String number;

    @Column(name = "complement", nullable = false)
    private String complement;

    public BillingAddressEntity() {
    }

    public Long getBillingAddressId() {
        return billingAddressId;
    }

    public void setBillingAddressId(Long billingAddressId) {
        this.billingAddressId = billingAddressId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String addess) {
        this.address = addess;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getComplement() {
        return complement;
    }

    public void setComplement(String complement) {
        this.complement = complement;
    }
}
