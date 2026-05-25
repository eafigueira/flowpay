package com.flowpay.api.dto;

import java.util.List;

public record SubjectsResponse(List<String> predefined, String hint) {
}
