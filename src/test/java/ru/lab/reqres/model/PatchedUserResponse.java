package ru.lab.reqres.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PatchedUserResponse(String job, String updatedAt) {
    public JobPatch change() {
        return new JobPatch(job);
    }
}
