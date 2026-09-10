package com.wedora.backend.guest.service;

import com.wedora.backend.guest.dto.GuestGroupRequest;
import com.wedora.backend.guest.dto.GuestGroupResponse;
import com.wedora.backend.guest.dto.GuestRequest;
import com.wedora.backend.guest.dto.GuestResponse;
import com.wedora.backend.guest.entity.Guest;
import com.wedora.backend.guest.entity.GuestGroup;
import com.wedora.backend.guest.entity.GuestSide;
import com.wedora.backend.guest.mapper.GuestMapper;
import com.wedora.backend.guest.repository.GuestGroupRepository;
import com.wedora.backend.guest.repository.GuestRepository;
import com.wedora.backend.guest.repository.WeddingTableRepository;
import com.wedora.backend.wedding.entity.Wedding;
import com.wedora.backend.wedding.service.WeddingAccessService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuestManagementServiceTest {
    @Mock GuestRepository guestRepository;
    @Mock GuestGroupRepository groupRepository;
    @Mock WeddingTableRepository tableRepository;
    @Mock GuestExcelService excelService;
    @Mock WeddingAccessService accessService;
    @Mock GuestMapper guestMapper;
    @InjectMocks GuestManagementService service;

    @Test
    void createGuestGroup_trimsNameAndSaves() {
        Long weddingId = 1L;
        Long userId = 10L;
        Wedding wedding = new Wedding();
        GuestGroup saved = new GuestGroup();
        saved.setId(5L);
        saved.setWedding(wedding);
        saved.setName("Bạn đại học");
        saved.setDescription("Bạn thân");

        when(accessService.getWeddingEntityById(weddingId)).thenReturn(wedding);
        when(groupRepository.findByWeddingIdAndName(weddingId, "Bạn đại học"))
                .thenReturn(Optional.empty());
        when(groupRepository.saveAndFlush(any(GuestGroup.class))).thenReturn(saved);

        GuestGroupResponse result = service.createGuestGroup(
                weddingId, userId,
                new GuestGroupRequest("  Bạn   đại học  ", " Bạn thân "));

        assertEquals(5L, result.id());
        assertEquals("Bạn đại học", result.name());
        verify(accessService).requireEditor(weddingId, userId);

        ArgumentCaptor<GuestGroup> captor = ArgumentCaptor.forClass(GuestGroup.class);
        verify(groupRepository).saveAndFlush(captor.capture());
        assertEquals("Bạn đại học", captor.getValue().getName());
        assertEquals("Bạn thân", captor.getValue().getDescription());
    }

    @Test
    void createGuest_withGroupFromSameWedding_assignsGroup() {
        Long weddingId = 1L;
        Long userId = 10L;
        Wedding wedding = new Wedding();
        wedding.setId(weddingId);
        GuestGroup group = new GuestGroup();
        group.setId(7L);
        group.setWedding(wedding);
        group.setName("Bạn đại học");

        Guest saved = new Guest();
        saved.setWedding(wedding);
        GuestResponse expected = mock(GuestResponse.class);

        when(accessService.getWeddingEntityById(weddingId)).thenReturn(wedding);
        when(groupRepository.findById(7L)).thenReturn(Optional.of(group));
        when(guestRepository.saveAndFlush(any(Guest.class))).thenReturn(saved);
        when(guestMapper.toResponse(any(Guest.class))).thenReturn(expected);

        GuestRequest request = new GuestRequest(
                " Nguyễn Văn A ", "0900000000", GuestSide.GROOM,
                7L, null, "", false, null);

        GuestResponse result = service.createGuest(weddingId, userId, request);

        assertSame(expected, result);
        ArgumentCaptor<Guest> captor = ArgumentCaptor.forClass(Guest.class);
        verify(guestRepository).saveAndFlush(captor.capture());
        assertEquals("Nguyễn Văn A", captor.getValue().getFullName());
        assertSame(group, captor.getValue().getGroup());
    }
}