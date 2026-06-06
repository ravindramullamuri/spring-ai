package com.gnr.openai.tools;

import java.time.LocalTime;
import java.time.ZoneId;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class TimeTool {
    private static final Logger logger = LoggerFactory.getLogger(TimeTool.class);

    @Tool(name = "current_local_time", description = "Get the current local time in HH:mm:ss format")
    String getCurrentLocalTime() {
        var currentTime = java.time.LocalTime.now().toString();
        logger.info("Current local time is: {}", currentTime);
        return currentTime;
    }

    @Tool(name = "current_date_time", description = "Get the current local date and time in timezone based on the system settings")
    LocalTime getCurrentDateTime(String timezone) {
        var currentDateTime = LocalTime.now(ZoneId.of(timezone));
        logger.info("Current local date and time is: {}", currentDateTime);
        return currentDateTime;
    }
}
