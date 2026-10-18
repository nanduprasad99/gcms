package com.nandu.gcms.service;

import com.nandu.gcms.dto.request.RefillRequest;
import com.nandu.gcms.dto.response.RefillResponse;

import java.util.List;

public interface RefillService {

    RefillResponse createRefill(RefillRequest request);

    List<RefillResponse> getAllRefills();

    RefillResponse getRefillById(Long refillId);

    RefillResponse approveRefill(Long refillId);

    RefillResponse rejectRefill(Long refillId);

    RefillResponse markLoadedForRefill(Long refillId);

    RefillResponse completeRefill(Long refillId);
}