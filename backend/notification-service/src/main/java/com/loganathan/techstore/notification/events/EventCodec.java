package com.loganathan.techstore.notification.events;

import org.springframework.stereotype.Component;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

@Component
public class EventCodec {
    private final JsonMapper mapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    public String write(OrderEvent event) {
        return mapper.writeValueAsString(event);
    }

    public OrderEvent read(String payload) {
        return mapper.readValue(payload, OrderEvent.class);
    }
}
