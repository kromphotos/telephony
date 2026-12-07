package com.kristina.ats.client;

import java.net.URI;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.kristina.ats.model.CallRequest;

@Component
public class TelephonyClient {
    private final RestTemplate restTemplate;//объект для отправки http запросов
    private final String baseUrl;//базовый адрес телефонии

    //RestTemplateBuilder builder — подготовленный Spring Boot объект для настройки HTTP-клиента
    public TelephonyClient(RestTemplateBuilder builder, @Value("${telephony.base-url}") String baseUrl) {
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(2))//установка соединения
                .setReadTimeout(Duration.ofSeconds(5))//ожидание данных при чтении ответа
                .build();//Создаёт настроенный RestTemplate
        this.baseUrl = baseUrl;
    }

    //сборка и отправление запроса
    public int startCall(CallRequest callRequest) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);//Content-Type: application/json

        //собираем тело и заголовок в 1 объект
        HttpEntity<CallRequest> request = new HttpEntity<>(callRequest, headers);

        //отправка запроса на телефоию
        try {
            return restTemplate
                    .postForEntity(baseUrl + "/api/calls", request, Void.class)
                    //воид - указание, что тело ответа преобразовывать в Java-объект не нужно
                    .getStatusCodeValue();//достаем из объекта число 200 и оно передается в контроллер
        } catch (HttpStatusCodeException e) {
            return e.getRawStatusCode();
        }
    }

    //отмена звонка
    public int cancelCall(String phoneNumber) {
        URI uri = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .pathSegment("api", "calls", "{phoneNumber}")
                .encode()
                .buildAndExpand(phoneNumber)
                .toUri();
        try {
            //DELETE отправляется по уже собранному адресу uri, без тела запроса
            //путь зависит от номера-поэтому сами его собираем
            return restTemplate
                    .exchange(uri, HttpMethod.DELETE, HttpEntity.EMPTY, Void.class)
                    .getStatusCodeValue();
        } catch (HttpStatusCodeException e) {
            return e.getRawStatusCode();
        }
    }
}
