package com.san.urlshortener.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.san.urlshortener.entity.UrlMapping;
import com.san.urlshortener.kafka.UrlEventProducer;
import com.san.urlshortener.repository.UrlMappingRepository;
import com.san.urlshortener.util.Base62Encoder;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlMappingRepository repository;
    private final StringRedisTemplate redisTemplate;
    private final UrlEventProducer producer;
    
    private static final String CACHE_PREFIX = "url:";


    public String shortenUrl(String originalUrl) {
       // String shortCode = generateShortCode();

    	  // Step 1: Save without short code
        UrlMapping mapping = UrlMapping.builder()
                .originalUrl(originalUrl)
                .createdAt(LocalDateTime.now())
                .build();

        mapping = repository.save(mapping);

        // Step 2: Generate Base62 using ID
        String shortCode = Base62Encoder.encode(mapping.getId());
        
     // Optional: preload cache
        redisTemplate.opsForValue()
                .set(CACHE_PREFIX + shortCode, originalUrl, Duration.ofHours(1));

        // Step 3: Update entity
        mapping.setShortCode(shortCode);
        repository.save(mapping);
        
        //Here 2 DB calls Happening we can avoid this by ID generators (Snowflake, etc.) to avoid this

        
        producer.sendEvent("Short URL created: " + shortCode);
        
        return shortCode;
    }

    public Optional<String> getOriginalUrl(String shortCode) {
    	
    	 String key = CACHE_PREFIX + shortCode;
    	
    	// 🔥 Step 1: Check cache
        String cachedUrl = redisTemplate.opsForValue().get(key);
        if (cachedUrl != null) {
            return Optional.of(cachedUrl);
        }

        // 🔥 Step 2: Fallback to DB
        Optional<String> dbUrl = repository.findByShortCode(shortCode)
                .map(UrlMapping::getOriginalUrl);

        // 🔥 Step 3: Update cache
        dbUrl.ifPresent(url ->
                redisTemplate.opsForValue()
                        .set(key, url, Duration.ofHours(1))
        );

        return dbUrl;
    }

    private String generateShortCode() {
        return UUID.randomUUID().toString().substring(0, 6);
    }
}