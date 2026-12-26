package ru.lab.reqres.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;

public record NotFoundResponse(@JsonProperty("_meta") JsonNode metadata) {}
