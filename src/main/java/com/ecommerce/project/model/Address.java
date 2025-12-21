package com.ecommerce.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name="addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer addressId;

    @NotBlank
    @Size(min=5 , message="Building Name is must be of length 5")
    private String buildingName;

    @NotBlank
    @Size(min=5 , message="City is must be of length 5")
    private String city;

    @NotBlank
    @Size(min=5 , message="Country is must be of length 5")
    private String country;

    @NotBlank
    @Size(min=5 , message="Pincode is must be of length 5")
    private String pincode;

    @NotBlank
    @Size(min=5 , message="State is must be of length 5")
    private String state;

    @NotBlank
    @Size(min=5 , message="Street is must be of length 5")
    private String street;

    @ToString.Exclude
    @ManyToMany(mappedBy = "addresses")
    private List<User>user=new ArrayList<>();

    public Address(String buildingName, String city, String country, String pincode, String state, String street) {
        this.buildingName = buildingName;
        this.city = city;
        this.country = country;
        this.pincode = pincode;
        this.state = state;
        this.street = street;
    }
}

