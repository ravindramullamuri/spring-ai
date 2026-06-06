package com.gnr.openai.controller;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gnr.openai.model.CountryCities;

@RestController
@RequestMapping("/api")
public class StructuredOutputController {
    private ChatClient chatClient;

    public StructuredOutputController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/country-cities")
    public ResponseEntity<CountryCities> getCountryCities(@RequestParam String message) {
        CountryCities countryCities = chatClient.prompt()
                .user(message)
                .call()
                .entity(CountryCities.class);
        return ResponseEntity.ok(countryCities);
    }

    @GetMapping("/list")
    public ResponseEntity<List<String>> cityList(@RequestParam String message) {
        List<String> countryCities = chatClient.prompt()
                .user(message)
                .call()
                .entity(new ListOutputConverter());
        return ResponseEntity.ok(countryCities);
    }

    @GetMapping("/list-with-map")
    public ResponseEntity<Map<String, Object>> genericMap(@RequestParam String message) {
        Map<String, Object> countryCities = chatClient.prompt()
                .user(message)
                .call()
                .entity(new MapOutputConverter());
        return ResponseEntity.ok(countryCities);
    }

}
