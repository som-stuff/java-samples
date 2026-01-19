package com.ps.java_samples.integration;

import com.ps.java_samples.model.Task;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

import java.util.List;

public interface TaskApiGateway {
    @GetExchange("/tasks/{id}")
    Task getTask(@PathVariable("id") Integer entityType);
}
