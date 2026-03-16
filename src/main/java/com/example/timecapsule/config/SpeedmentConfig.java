package com.example.timecapsule.config;

import com.example.timecapsule.persistence.TimecapsuleApplication;
import com.example.timecapsule.persistence.TimecapsuleApplicationBuilder;
import com.example.timecapsule.persistence.timecapsule.public_.location.LocationManager;
import com.example.timecapsule.persistence.timecapsule.public_.media_file.MediaFileManager;
import com.example.timecapsule.persistence.timecapsule.public_.memory.MemoryManager;

import com.example.timecapsule.persistence.timecapsule.public_.memory_tag.MemoryTagManager;
import com.example.timecapsule.persistence.timecapsule.public_.tag.TagManager;
import com.speedment.runtime.core.component.transaction.TransactionComponent;
import com.speedment.runtime.core.component.transaction.TransactionHandler;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpeedmentConfig {

    @Bean(destroyMethod = "stop")
    public TimecapsuleApplication speedmentApplication(SpeedmentProperties p) {
        return new TimecapsuleApplicationBuilder()
                .withIpAddress(p.getIp())
                .withPort(p.getPort())
                .withUsername(p.getUsername())
                .withPassword(p.getPassword())
                .build();
    }

    @Bean
    public MemoryManager memoryManager(TimecapsuleApplication app) {
        return app.getOrThrow(MemoryManager.class);
    }

    @Bean
    public TagManager tagManager(TimecapsuleApplication app) {
        return app.getOrThrow(TagManager.class);
    }

    @Bean
    public MemoryTagManager memoryTagManager(TimecapsuleApplication app) {
        return app.getOrThrow(MemoryTagManager.class);
    }

    @Bean
    public MediaFileManager mediaFileManager(TimecapsuleApplication app) {
        return app.getOrThrow(MediaFileManager.class);
    }

    @Bean
    public LocationManager locationManager(TimecapsuleApplication app) {
        return app.getOrThrow(LocationManager.class);
    }

    @Bean
    public TransactionHandler transactionHandler(TimecapsuleApplication app) {
        TransactionComponent tc = app.getOrThrow(TransactionComponent.class);
        return tc.createTransactionHandler();
    }
}