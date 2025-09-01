package com.example.demo.Model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Gender{
    male,
    female;
    @JsonCreator
    public static Gender fromString(String value){
        return Gender.valueOf(value.trim().toLowerCase());

    }
}