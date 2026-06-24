package com.bajaj.bfhl.service.impl;

import com.bajaj.bfhl.dto.BfhlRequest;
import com.bajaj.bfhl.dto.BfhlResponse;
import com.bajaj.bfhl.service.BfhlService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementation of BfhlService that processes mixed data arrays
 * and categorizes elements into numbers, alphabets, and special characters.
 */
@Service
public class BfhlServiceImpl implements BfhlService {

    @Value("${app.user.full-name}")
    private String fullName;

    @Value("${app.user.dob}")
    private String dob;

    @Value("${app.user.email}")
    private String email;

    @Value("${app.user.roll-number}")
    private String rollNumber;

    @Override
    public BfhlResponse processData(BfhlRequest request) {
        List<String> data = request.getData();

        List<String> evenNumbers = new ArrayList<>();
        List<String> oddNumbers = new ArrayList<>();
        List<String> alphabets = new ArrayList<>();
        List<String> specialCharacters = new ArrayList<>();
        int sumOfNumbers = 0;

        for (String item : data) {
            if (item == null || item.isEmpty()) {
                continue;
            }

            if (isNumber(item)) {
                // It's a number
                int num = Integer.parseInt(item);
                sumOfNumbers += num;
                if (num % 2 == 0) {
                    evenNumbers.add(item);
                } else {
                    oddNumbers.add(item);
                }
            } else if (isAlphabet(item)) {
                // It's an alphabet - store in uppercase
                alphabets.add(item.toUpperCase());
            } else {
                // It's a special character
                specialCharacters.add(item);
            }
        }

        // Build alternating caps reversed concatenation
        String alternatingCapsReversed = buildAlternatingCapsReversed(data);

        // Build user_id: full_name_ddmmyyyy
        String userId = fullName.toLowerCase() + "_" + dob;

        return BfhlResponse.builder()
                .isSuccess(true)
                .userId(userId)
                .email(email)
                .rollNumber(rollNumber)
                .evenNumbers(evenNumbers)
                .oddNumbers(oddNumbers)
                .alphabets(alphabets)
                .specialCharacters(specialCharacters)
                .sumOfNumbers(sumOfNumbers)
                .alphabetsConcatenatedReverseAlternatingCaps(alternatingCapsReversed)
                .build();
    }

    /**
     * Checks if a string represents a valid integer number.
     */
    private boolean isNumber(String item) {
        try {
            Integer.parseInt(item);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks if a string is a single alphabetical character.
     */
    private boolean isAlphabet(String item) {
        return item.length() == 1 && Character.isLetter(item.charAt(0));
    }

    /**
     * Collects all alphabetical characters from the input,
     * reverses their order, and applies alternating caps
     * (index 0 = uppercase, index 1 = lowercase, etc.).
     */
    String buildAlternatingCapsReversed(List<String> data) {
        // Collect all alphabet characters from input
        List<String> allAlphabets = new ArrayList<>();
        for (String item : data) {
            if (item != null && isAlphabet(item)) {
                allAlphabets.add(item);
            }
        }

        if (allAlphabets.isEmpty()) {
            return "";
        }

        // Reverse the list
        Collections.reverse(allAlphabets);

        // Concatenate with alternating caps
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < allAlphabets.size(); i++) {
            if (i % 2 == 0) {
                sb.append(allAlphabets.get(i).toUpperCase());
            } else {
                sb.append(allAlphabets.get(i).toLowerCase());
            }
        }

        return sb.toString();
    }
}
