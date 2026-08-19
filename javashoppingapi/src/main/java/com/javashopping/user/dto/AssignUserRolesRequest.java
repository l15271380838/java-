package com.javashopping.user.dto;

import java.util.List;

public record AssignUserRolesRequest(List<Long> roleIds) {
}
