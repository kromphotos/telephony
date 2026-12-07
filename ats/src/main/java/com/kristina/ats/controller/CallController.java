package com.kristina.ats.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;

import com.kristina.ats.client.TelephonyClient;
import com.kristina.ats.model.CallRequest;

@RestController
public class CallController {
    private final TelephonyClient telephonyClient;
    
    public CallController(TelephonyClient telephonyClient) {
        this.telephonyClient = telephonyClient;
    }
    
    //куда приходит запрос - позвонить(с клиента АТС на сервер АТС)
    @PostMapping(path = "/calls", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> startCall(@RequestBody CallRequest callRequest) {
        String phoneNumber = callRequest.getPhoneNumber();
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        //здесь начинается отправка на телефониую запроса
        try {
            int status = telephonyClient.startCall(callRequest);
            return ResponseEntity.status(status).build();//создаёт новый HTTP-ответ, уже от АТС её клиенту
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }
    }
    
    //номер берем из пути а не из тела запроса!
    @DeleteMapping("/calls/{phoneNumber}")
    public ResponseEntity<Void> cancelCall(@PathVariable("phoneNumber") String phoneNumber) {
        if (phoneNumber.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            int status = telephonyClient.cancelCall(phoneNumber);
            return ResponseEntity.status(status).build();
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }
    }
}
