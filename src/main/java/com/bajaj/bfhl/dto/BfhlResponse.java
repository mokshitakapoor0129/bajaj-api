package com.bajaj.bfhl.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for the /bfhl POST endpoint.
 * Contains processed results of the input data array.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BfhlResponse {

    @JsonProperty("is_success")
    private boolean isSuccess;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("email")
    private String email;

    @JsonProperty("roll_number")
    private String rollNumber;

    @JsonProperty("even_numbers")
    private List<String> evenNumbers;

    @JsonProperty("odd_numbers")
    private List<String> oddNumbers;

    @JsonProperty("alphabets")
    private List<String> alphabets;

    @JsonProperty("special_characters")
    private List<String> specialCharacters;

    @JsonProperty("sum_of_numbers")
    private int sumOfNumbers;

    @JsonProperty("alphabets_concatenated_reverse_alternating_caps")
    private String alphabetsConcatenatedReverseAlternatingCaps;
}
