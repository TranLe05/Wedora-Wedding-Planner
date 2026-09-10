package com.wedora.backend.admin.dto;

public record AdminStatsResponse(
        long totalUsers,
        long activeUsers,
        long inactiveUsers,
        long newUsersLast7Days,
        long totalWeddings
) {

}