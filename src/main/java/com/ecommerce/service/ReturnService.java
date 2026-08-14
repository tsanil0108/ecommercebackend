package com.ecommerce.service;

import com.ecommerce.dto.request.ReturnRequest;
import com.ecommerce.dto.response.ReturnResponse;
import com.ecommerce.enums.ReturnStatus;

public interface ReturnService {
    ReturnResponse requestReturn(Long userId, ReturnRequest request);
    ReturnResponse updateReturnStatus(Long returnId, ReturnStatus status);
}