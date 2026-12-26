package ru.lab.reqres.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UpdatedUserResponse(String name, String job, String updatedAt) {
    public UserJob userJob() {
        return new UserJob(name, job);
    }
}
