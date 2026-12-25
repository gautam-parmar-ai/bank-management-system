package com.gautam.bank.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

@Entity
@Table(name = "customers")
public class Customer {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   public Long getId(){
    return id;
   }

   @NotBlank(message = "First name is required")
   @Column(nullable = false, length = 100)
   private String firstName;

   @NotBlank(message = "Last name is required")
   @Column(nullable = false)
   private String lastName;

   @NotBlank(message = "Email is required")
   @Email(message = "Please provide a valid email address")
   @Column(unique = true, nullable = false)
   private String email;

   @NotBlank(message = "Phone number is required")
   @Column(nullable = false)
   private String phoneNumber;

   private String address;

   @Past(message = "Date of birth must be in the past")
   private LocalDate dateOfBirth;

   
   public String getFirstName() {
    return firstName;
}
   public void setFirstName(String firstName) {
    this.firstName = firstName;
   }
   public String getLastName() {
    return lastName;
   }
   public void setLastName(String lastName) {
    this.lastName = lastName;
   }
   public String getEmail() {
    return email;
   }
   public void setEmail(String email) {
    this.email = email;
   }
   public String getPhoneNumber() {
    return phoneNumber;
   }
   public void setPhoneNumber(String phoneNumber) {
    this.phoneNumber = phoneNumber;
   }
   public String getAddress() {
    return address;
   }
   public void setAddress(String address) {
    this.address = address;
   }
   public LocalDate getDateOfBirth() {
    return dateOfBirth;
   }
   public void setDateOfBirth(LocalDate dateOfBirth) {
    this.dateOfBirth = dateOfBirth;
   }
   
   protected Customer(){

   }

   public Customer(String firstName, String lastName, String email){

        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;

   }

}
