package com.sjioa2.taskflow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskFlowApplicationTests {
    @Test
    void applicationEntryPointExists() {
        assertTrue(TaskFlowApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }
}
