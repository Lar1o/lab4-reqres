package ru.lab.reqres.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UserData(
        int id,
        String email,
        @JsonProperty("first_name") String firstName,
        @JsonProperty("last_name") String lastName,
        String avatar
) {}
