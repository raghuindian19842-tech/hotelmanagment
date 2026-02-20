package com.hotel.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class UserSummary {
    private Long userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private Boolean isVip;
}
