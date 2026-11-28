package com.securepay.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class RegisterRequest {
    @Email
    @NotBlank
    @Size(max=255)
    private String email;

    @NotBlank
    @Size(min=12,max=72)
    private String password;

    @NotBlank
    @Size(min=12,max=72)
    private String confirmPassword;

    public RegisterRequest(){}

    public String getEmail(){
        return email;
    }

    public void setEmail(String email){
        this.email=email;
    }

    public String getPassword(){
        return password;
    }

    public void setPassword(String password){
        this.password=password;
    }

    public String getConfirmPassword(){
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword){
        this.confirmPassword = confirmPassword;
    }

}