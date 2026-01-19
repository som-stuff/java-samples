package com.ps.java_samples.integration;

import com.ps.java_samples.model.Task;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;


@Slf4j
@Component
public class TaskApiAdapter {
    private final TaskApiGateway taskApiGateway;


    public TaskApiAdapter(RestClient restClient) {
        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        this.taskApiGateway = factory.createClient(TaskApiGateway.class);
    }

    public Task getTask(Integer taskId) {
        try {
            return taskApiGateway.getTask(taskId);
        } catch (Exception ex) {
            log.error("Exception during payment processing: ", ex);
            throw new RuntimeException("Error fetching task", ex);
        }
    }
}
