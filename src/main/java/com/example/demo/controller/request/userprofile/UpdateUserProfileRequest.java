package com.example.demo.controller.request.userprofile;

import com.example.demo.model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Date;
import java.util.Set;

@Data
public class UpdateUserProfileRequest {

    private String phoneNumber;

    private int age;

    private String gender;

    private String address;

    private String city;

    private Date dob;
}