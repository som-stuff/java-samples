package com.ps.java_samples.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Task {
    private int id;
    private String name;
    private Status status;

    public enum Status {
        RUNNING,
        COMPLETED,
        FAILED
    }

}
