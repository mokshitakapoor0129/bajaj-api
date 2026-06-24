package com.bajaj.bfhl.service;

import com.bajaj.bfhl.dto.BfhlRequest;
import com.bajaj.bfhl.dto.BfhlResponse;
import com.bajaj.bfhl.service.impl.BfhlServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BfhlServiceImpl.
 */
@SpringBootTest
class BfhlServiceImplTest {

    @Autowired
    private BfhlService bfhlService;

    // ==================== Happy Path Tests ====================

    @Test
    @DisplayName("Should correctly categorize mixed data with numbers, alphabets, and special characters")
    void testProcessData_MixedInput() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("1", "a", "3", "b", "5", "@", "C"));
        BfhlResponse response = bfhlService.processData(request);

        assertTrue(response.isSuccess());
        assertNotNull(response.getUserId());
        assertNotNull(response.getEmail());
        assertNotNull(response.getRollNumber());

        // Odd numbers: 1, 3, 5
        assertEquals(Arrays.asList("1", "3", "5"), response.getOddNumbers());
        // Even numbers: none
        assertTrue(response.getEvenNumbers().isEmpty());
        // Alphabets (uppercase): A, B, C
        assertEquals(Arrays.asList("A", "B", "C"), response.getAlphabets());
        // Special characters: @
        assertEquals(Arrays.asList("@"), response.getSpecialCharacters());
        // Sum: 1 + 3 + 5 = 9
        assertEquals(9, response.getSumOfNumbers());
    }

    @Test
    @DisplayName("Should correctly separate even and odd numbers")
    void testProcessData_EvenAndOddNumbers() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("2", "4", "6", "1", "3"));
        BfhlResponse response = bfhlService.processData(request);

        assertTrue(response.isSuccess());
        assertEquals(Arrays.asList("2", "4", "6"), response.getEvenNumbers());
        assertEquals(Arrays.asList("1", "3"), response.getOddNumbers());
        assertEquals(16, response.getSumOfNumbers());
    }

    @Test
    @DisplayName("Should handle only alphabets input")
    void testProcessData_OnlyAlphabets() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("a", "b", "c", "d"));
        BfhlResponse response = bfhlService.processData(request);

        assertTrue(response.isSuccess());
        assertEquals(Arrays.asList("A", "B", "C", "D"), response.getAlphabets());
        assertTrue(response.getEvenNumbers().isEmpty());
        assertTrue(response.getOddNumbers().isEmpty());
        assertTrue(response.getSpecialCharacters().isEmpty());
        assertEquals(0, response.getSumOfNumbers());
    }

    @Test
    @DisplayName("Should handle only numbers input")
    void testProcessData_OnlyNumbers() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("10", "20", "15"));
        BfhlResponse response = bfhlService.processData(request);

        assertTrue(response.isSuccess());
        assertEquals(Arrays.asList("10", "20"), response.getEvenNumbers());
        assertEquals(Arrays.asList("15"), response.getOddNumbers());
        assertEquals(45, response.getSumOfNumbers());
        assertTrue(response.getAlphabets().isEmpty());
    }

    @Test
    @DisplayName("Should handle only special characters input")
    void testProcessData_OnlySpecialChars() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("@", "#", "$", "!"));
        BfhlResponse response = bfhlService.processData(request);

        assertTrue(response.isSuccess());
        assertEquals(Arrays.asList("@", "#", "$", "!"), response.getSpecialCharacters());
        assertTrue(response.getEvenNumbers().isEmpty());
        assertTrue(response.getOddNumbers().isEmpty());
        assertTrue(response.getAlphabets().isEmpty());
        assertEquals(0, response.getSumOfNumbers());
    }

    @Test
    @DisplayName("Should handle empty data array")
    void testProcessData_EmptyArray() {
        BfhlRequest request = new BfhlRequest(Collections.emptyList());
        BfhlResponse response = bfhlService.processData(request);

        assertTrue(response.isSuccess());
        assertTrue(response.getEvenNumbers().isEmpty());
        assertTrue(response.getOddNumbers().isEmpty());
        assertTrue(response.getAlphabets().isEmpty());
        assertTrue(response.getSpecialCharacters().isEmpty());
        assertEquals(0, response.getSumOfNumbers());
        assertEquals("", response.getAlphabetsConcatenatedReverseAlternatingCaps());
    }

    // ==================== Alternating Caps Reversed Tests ====================

    @Test
    @DisplayName("Should build alternating caps reversed string correctly")
    void testProcessData_AlternatingCapsReversed() {
        // Input alphabets: a, b, c, d
        // Reversed: d, c, b, a
        // Alternating caps: D, c, B, a
        BfhlRequest request = new BfhlRequest(Arrays.asList("a", "b", "c", "d"));
        BfhlResponse response = bfhlService.processData(request);

        assertEquals("DcBa", response.getAlphabetsConcatenatedReverseAlternatingCaps());
    }

    @Test
    @DisplayName("Should handle single alphabet for alternating caps")
    void testProcessData_SingleAlphabetAlternatingCaps() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("x"));
        BfhlResponse response = bfhlService.processData(request);

        assertEquals("X", response.getAlphabetsConcatenatedReverseAlternatingCaps());
    }

    @Test
    @DisplayName("Should return empty string for alternating caps when no alphabets present")
    void testProcessData_NoAlphabetsAlternatingCaps() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("1", "2", "@"));
        BfhlResponse response = bfhlService.processData(request);

        assertEquals("", response.getAlphabetsConcatenatedReverseAlternatingCaps());
    }

    // ==================== User ID Format Tests ====================

    @Test
    @DisplayName("Should return user_id in correct format: fullname_ddmmyyyy")
    void testProcessData_UserIdFormat() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("1"));
        BfhlResponse response = bfhlService.processData(request);

        assertNotNull(response.getUserId());
        assertTrue(response.getUserId().contains("_"));
        // user_id should be in lowercase
        assertEquals(response.getUserId(), response.getUserId().toLowerCase());
    }

    // ==================== Edge Case Tests ====================

    @Test
    @DisplayName("Should handle negative numbers")
    void testProcessData_NegativeNumbers() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("-2", "-3", "4"));
        BfhlResponse response = bfhlService.processData(request);

        assertTrue(response.isSuccess());
        assertEquals(Arrays.asList("-2", "4"), response.getEvenNumbers());
        assertEquals(Arrays.asList("-3"), response.getOddNumbers());
        assertEquals(-1, response.getSumOfNumbers());
    }

    @Test
    @DisplayName("Should handle zero")
    void testProcessData_Zero() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("0"));
        BfhlResponse response = bfhlService.processData(request);

        assertTrue(response.isSuccess());
        assertEquals(Arrays.asList("0"), response.getEvenNumbers());
        assertTrue(response.getOddNumbers().isEmpty());
        assertEquals(0, response.getSumOfNumbers());
    }

    @Test
    @DisplayName("Should handle mixed case alphabets")
    void testProcessData_MixedCaseAlphabets() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("A", "b", "C", "d"));
        BfhlResponse response = bfhlService.processData(request);

        // All alphabets should be stored as uppercase
        assertEquals(Arrays.asList("A", "B", "C", "D"), response.getAlphabets());
    }

    @Test
    @DisplayName("Should correctly identify multi-character special strings")
    void testProcessData_MultiCharSpecial() {
        // Multi-character strings that aren't numbers are treated as special characters
        BfhlRequest request = new BfhlRequest(Arrays.asList("abc", "12x", "!!"));
        BfhlResponse response = bfhlService.processData(request);

        assertTrue(response.isSuccess());
        // "abc" is multi-char, not a single alphabet -> special char
        // "12x" is not a valid number -> special char
        // "!!" is special char
        assertEquals(Arrays.asList("abc", "12x", "!!"), response.getSpecialCharacters());
    }

    // ==================== is_success Tests ====================

    @Test
    @DisplayName("Should always return is_success as true for valid requests")
    void testProcessData_IsSuccessTrue() {
        BfhlRequest request = new BfhlRequest(Arrays.asList("1", "a"));
        BfhlResponse response = bfhlService.processData(request);

        assertTrue(response.isSuccess());
    }
}
