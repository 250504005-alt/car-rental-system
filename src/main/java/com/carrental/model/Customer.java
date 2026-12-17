package com.carrental.model;

import java.util.Objects;

public class Customer {

    public static final int MIN_RENTAL_AGE = 21;
    public static final int MIN_LICENSE_YEARS = 2;

    private final String id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final int age;
    private final int licenseYears;

    public Customer(String id, String fullName, String email, String phone) {
        this(id, fullName, email, phone, 25, 5);
    }

    public Customer(String id, String fullName, String email, String phone, int age, int licenseYears) {
        this.id = Objects.requireNonNull(id, "Müşteri kimliği boş olamaz");
        this.fullName = Objects.requireNonNull(fullName, "Ad soyad boş olamaz");
        this.email = Objects.requireNonNull(email, "E-posta boş olamaz");
        this.phone = Objects.requireNonNull(phone, "Telefon boş olamaz");
        if (age < 0) {
            throw new IllegalArgumentException("Yaş negatif olamaz");
        }
        if (licenseYears < 0) {
            throw new IllegalArgumentException("Ehliyet süresi negatif olamaz");
        }
        this.age = age;
        this.licenseYears = licenseYears;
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

    public int getAge() {
        return age;
    }

    public int getLicenseYears() {
        return licenseYears;
    }

    @Override
    public String toString() {
        return fullName + " (" + email + ")";
    }
}
