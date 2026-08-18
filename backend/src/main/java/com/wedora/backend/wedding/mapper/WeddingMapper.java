package com.wedora.backend.wedding.mapper;

import com.wedora.backend.wedding.dto.CreateWeddingRequest;
import com.wedora.backend.wedding.dto.UpdateWeddingRequest;
import com.wedora.backend.wedding.dto.WeddingResponse;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.membership.entity.MemberRole;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class WeddingMapper {
    public Wedding toEntity(CreateWeddingRequest request) {
        Wedding wedding = new Wedding();

        wedding.setWeddingName(normalizeRequiredText(request.weddingName()));
        wedding.setWeddingDate(request.weddingDate());
        wedding.setWeddingTime(request.weddingTime());
        wedding.setLocation(normalizeOptionalText(request.location()));
        wedding.setStyle(normalizeOptionalText(request.style()));
        wedding.setTotalBudget(defaultBudget(request.totalBudget()));
        wedding.setGuestCountEst(defaultGuestCount(request.guestCountEst()));

        return wedding;
    }

    public void updateEntity(UpdateWeddingRequest request, Wedding wedding) {
        wedding.setWeddingName(normalizeRequiredText(request.weddingName()));
        wedding.setWeddingDate(request.weddingDate());
        wedding.setWeddingTime(request.weddingTime());
        wedding.setLocation(normalizeOptionalText(request.location()));
        wedding.setStyle(normalizeOptionalText(request.style()));
        wedding.setTotalBudget(defaultBudget(request.totalBudget()));
        wedding.setGuestCountEst(defaultGuestCount(request.guestCountEst()));
    }

    public WeddingResponse toResponse(Wedding wedding, MemberRole myRole) {
        return new WeddingResponse(
                wedding.getId(),
                wedding.getWeddingName(),
                wedding.getWeddingDate(),
                wedding.getWeddingTime(),
                wedding.getLocation(),
                wedding.getStyle(),
                wedding.getTotalBudget(),
                wedding.getGuestCountEst(),
                wedding.getCoupleAvatarUrl(),
                wedding.getCreatedBy().getId(),
                wedding.getCreatedBy().getFullName(),
                myRole,
                wedding.getVersion(),
                wedding.getCreatedAt(),
                wedding.getUpdatedAt()
        );
    }

    public List<WeddingResponse> toResponseList(List<WeddingWithRole> weddings) {
        return weddings.stream().map(item -> toResponse(item.wedding(), item.myRole())).toList();
    }

    private String normalizeRequiredText(String value) {
        return value.trim().replaceAll("\\s+", " ");
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) return null;

        return value.trim().replaceAll("\\s+", " ");
    }

    private BigDecimal defaultBudget(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Integer defaultGuestCount(Integer value) {
        return value == null ? 0 : value;
    }

    public record WeddingWithRole(Wedding wedding, MemberRole myRole) {}
}
