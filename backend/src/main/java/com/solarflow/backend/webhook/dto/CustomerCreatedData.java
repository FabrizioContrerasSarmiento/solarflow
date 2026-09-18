package com.solarflow.backend.webhook.dto;

public class CustomerCreatedData {
    private Long customerId;
    private String name;
    private String email;
    private String phone;
    private String taxId;
    private String status;

    public CustomerCreatedData() {}

    public CustomerCreatedData(Long customerId, String name, String email, String phone, String taxId, String status) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.taxId = taxId;
        this.status = status;
    }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getTaxId() { return taxId; }
    public void setTaxId(String taxId) { this.taxId = taxId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

