package ru.lab.reqres.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ResourceData(
        int id,
        String name,
        int year,
        String color,
        @JsonProperty("pantone_value") String pantoneValue
) {}
