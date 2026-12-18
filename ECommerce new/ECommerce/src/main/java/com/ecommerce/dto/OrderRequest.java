package com.ecommerce.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderRequest {

    @NotBlank(message = "Name must not be empty")
    private String name;

    @NotBlank(message = "Surname must not be empty")
    private String surname;

    @NotBlank(message = "Email must not be empty")
    @Email(message = "Email has invalid format")
    private String email;

    @NotBlank(message = "Phone must not be empty")
    private String phone;

    @NotBlank(message = "Country must not be empty")
    private String country;

    @NotBlank(message = "City must not be empty")
    private String city;

    @NotBlank(message = "Address must not be empty")
    private String address;

    @NotBlank(message = "Zip code must not be empty")
    private String zipCode;
}
