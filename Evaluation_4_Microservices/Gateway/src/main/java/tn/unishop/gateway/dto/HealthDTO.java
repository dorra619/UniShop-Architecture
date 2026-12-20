package tn.unishop.gateway.dto;

public record HealthDTO(String service, String status, int port, String routes) {}
