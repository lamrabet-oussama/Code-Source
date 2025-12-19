package com.oussamalamrabet.hotel.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionToken implements Serializable {
    private static final long serialVersionUID = 1L;

    private String token;
    private String email;
    private Long userId;
    private LocalDateTime creationTime;
    private LocalDateTime lastAccessTime;
    private boolean active;

    public boolean isExpired(int timeoutMinutes) {
        if (!active) {
            return true;
        }

        long minutesInactive = java.time.Duration.between(lastAccessTime, LocalDateTime.now()).toMinutes();
        return minutesInactive > timeoutMinutes;
    }

    public void refresh() {
        this.lastAccessTime = LocalDateTime.now();
    }
}

