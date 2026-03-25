package com.leavemanagement.dto;

import jakarta.validation.constraints.NotNull;

public record ApproveLeaveRequest(
        @NotNull Boolean approve,
        String comments,
        String processedBy
) {}
