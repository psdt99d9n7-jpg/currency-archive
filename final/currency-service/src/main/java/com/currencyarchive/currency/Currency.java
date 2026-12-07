package com.currencyarchive.currency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "currencies")
public class Currency {

    @Id
    @NotBlank
    @Pattern(regexp = "[A-Za-z]{3}", message = "код валюты состоит из трёх латинских букв")
    @Column(length = 3)
    private String code;

    @NotBlank
    @Column(nullable = false)
    private String name;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
