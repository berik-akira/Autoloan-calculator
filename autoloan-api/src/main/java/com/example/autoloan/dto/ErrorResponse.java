package com.example.autoloan.dto;

import java.util.List;

public record ErrorResponse(String message, List<String> details) {}