package com.kce.shopverse.order.model;

public class ShippingAddress {

    private String street;
    private String city;
    private String state;
    private String pincode;

    // ✅ ADD THIS
    private String phoneNumber;

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    // ✅ GETTER
    public String getPhoneNumber() {
        return phoneNumber;
    }

    // ✅ SETTER
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}