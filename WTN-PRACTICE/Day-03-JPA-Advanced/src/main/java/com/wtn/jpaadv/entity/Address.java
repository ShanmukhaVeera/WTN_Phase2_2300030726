package com.wtn.jpaadv.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "addresses")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String street;
    private String city;
    private String state;
    private String pinCode;

    public Address() {}
    public Address(String street, String city, String state, String pinCode) {
        this.street = street; this.city = city; this.state = state; this.pinCode = pinCode;
    }

    public Long getId() { return id; }
    public String getStreet() { return street; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPinCode() { return pinCode; }
}
