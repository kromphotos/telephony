package com.kristina.ats.model;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
//пропустить поля у которых значение налл(не добавлять их в результат)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CallEvent {
    public enum Type {
        INCOMING,
        CANCELLED,
        ANSWERED,
        ENDED
    }
    
    private final Type type;
    private final String phoneNumber;
    private final Long extensionNumber;
    private final String operatorName;
    private final Instant time;
    
    @JsonCreator
    public CallEvent(
            @JsonProperty("type") Type type,
            @JsonProperty("phoneNumber") String phoneNumber,
            @JsonProperty("extensionNumber") Long extensionNumber,
            @JsonProperty("operatorName") String operatorName,
            @JsonProperty("time") Instant time) {
        this.type = type;
        this.phoneNumber = phoneNumber;
        this.extensionNumber = extensionNumber;
        this.operatorName = operatorName;
        this.time = time;
    }
    
    public Type getType() {
        return type;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public Long getExtensionNumber() {
        return extensionNumber;
    }
    
    public String getOperatorName() {
        return operatorName;
    }
    
    public Instant getTime() {
        return time;
    }
}
