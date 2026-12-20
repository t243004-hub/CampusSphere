package com.campussphere.model;

import jakarta.validation.constraints.Size;

public record JoinStudyGroupRequest(@Size(max = 16) String inviteCode) { }
