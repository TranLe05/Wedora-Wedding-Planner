package com.wedora.backend.wedding.service;

import com.wedora.backend.wedding.dto.CreateWeddingRequest;
import com.wedora.backend.wedding.dto.UpdateWeddingRequest;
import com.wedora.backend.wedding.dto.WeddingResponse;
import com.wedora.backend.wedding.dto.WeddingDashboardResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IWeddingService {
    WeddingResponse createWedding(Long currentUserId, CreateWeddingRequest request, MultipartFile coupleAvatar);

    List<WeddingResponse> getMyWeddings(Long currentUserId);

    WeddingResponse getWeddingById(Long weddingId, Long currentUserId);

    WeddingDashboardResponse getDashboard(Long weddingId, Long currentUserId);

    WeddingResponse updateWedding(Long weddingId, Long currentUserId, UpdateWeddingRequest request);

    WeddingResponse updateCoupleAvatar(Long weddingId, Long currentUserId, MultipartFile coupleAvatar);

    WeddingResponse deleteCoupleAvatar(Long weddingId, Long currentUserId);

    void deleteWedding(Long weddingId, Long currentUserId);
}