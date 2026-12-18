package com.campus.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserProfileDTO implements Serializable {

    private String name;

    private String email;

    private String sex;

    private String avatar;

    private String school;

    private String college;
}
