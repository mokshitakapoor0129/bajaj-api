package com.bajaj.bfhl.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for the /bfhl POST endpoint.
 * Accepts a mixed array of numbers, alphabets, and special characters as strings.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BfhlRequest {

    @NotNull(message = "Data array must not be null")
    private List<String> data;
}
