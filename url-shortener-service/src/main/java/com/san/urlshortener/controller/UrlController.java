package com.san.urlshortener.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.san.urlshortener.dto.UrlRequest;
import com.san.urlshortener.service.UrlService;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;

    @PostMapping("/shorten")
    public ResponseEntity<String> shorten(@RequestBody UrlRequest request) {
        String shortCode = urlService.shortenUrl(request.getUrl());
        return ResponseEntity.ok(shortCode);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Object> redirect(@PathVariable String shortCode) {
        return urlService.getOriginalUrl(shortCode)
                .map(url -> ResponseEntity
                        .status(302)
                        .location(URI.create(url))
                        .build())
                .orElse(ResponseEntity.notFound().build());
    }
}
