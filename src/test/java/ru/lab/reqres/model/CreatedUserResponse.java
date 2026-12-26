package ru.lab.reqres.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CreatedUserResponse(String name, String job, String id, String createdAt) {
    public UserJob userJob() {
        return new UserJob(name, job);
    }
}
