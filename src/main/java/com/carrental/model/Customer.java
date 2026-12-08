package com.carrental.model;

import java.util.Objects;

public class Customer {
    private final String id;
    private final String fullName;
    private final String email;
    private final String phone;

    public Customer(String id, String fullName, String email, String phone) {
        this.id = Objects.requireNonNull(id, "Müşteri kimliği boş olamaz");
        this.fullName = Objects.requireNonNull(fullName, "Ad soyad boş olamaz");
        this.email = Objects.requireNonNull(email, "E-posta boş olamaz");
        this.phone = Objects.requireNonNull(phone, "Telefon boş olamaz");
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return fullName + " (" + email + ")";
    }
}

