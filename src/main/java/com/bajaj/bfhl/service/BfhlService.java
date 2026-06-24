package com.bajaj.bfhl.service;

import com.bajaj.bfhl.dto.BfhlRequest;
import com.bajaj.bfhl.dto.BfhlResponse;

/**
 * Service interface for BFHL business logic.
 */
public interface BfhlService {

    /**
     * Processes the input data array and returns categorized results.
     *
     * @param request the request containing the data array
     * @return BfhlResponse with categorized and processed data
     */
    BfhlResponse processData(BfhlRequest request);
}
