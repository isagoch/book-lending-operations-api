package com.flexisaf.booklending.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.flexisaf.booklending.dto.request.MemberRequest;
import com.flexisaf.booklending.dto.response.MemberResponse;
import com.flexisaf.booklending.entity.BorrowStatus;
import com.flexisaf.booklending.entity.Member;
import com.flexisaf.booklending.exception.BusinessRuleException;
import com.flexisaf.booklending.repository.BorrowRecordRepository;
import com.flexisaf.booklending.repository.MemberRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private BorrowRecordRepository borrowRecordRepository;

    @InjectMocks
    private MemberService memberService;

    @Test
    void registerMemberValidReturnsMemberResponse() {
        MemberRequest request = new MemberRequest("Alex Reader", "alex@example.com", "M-1");
        when(memberRepository.existsByEmail("alex@example.com")).thenReturn(false);
        when(memberRepository.existsByMemberNumber("M-1")).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenAnswer(invocation -> {
            Member member = invocation.getArgument(0);
            member.setId(1L);
            return member;
        });

        MemberResponse response = memberService.registerMember(request);

        assertEquals(1L, response.getId());
        assertEquals("Alex Reader", response.getFullName());
        assertEquals("alex@example.com", response.getEmail());
        assertEquals("M-1", response.getMemberNumber());
    }

    @Test
    void registerMemberDuplicateEmailThrowsBusinessRuleException() {
        MemberRequest request = new MemberRequest("Alex Reader", "alex@example.com", "M-1");
        when(memberRepository.existsByEmail("alex@example.com")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> memberService.registerMember(request));

        verify(memberRepository, never()).save(any(Member.class));
    }

    @Test
    void registerMemberDuplicateNumberThrowsBusinessRuleException() {
        MemberRequest request = new MemberRequest("Alex Reader", "alex@example.com", "M-1");
        when(memberRepository.existsByEmail("alex@example.com")).thenReturn(false);
        when(memberRepository.existsByMemberNumber("M-1")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> memberService.registerMember(request));

        verify(memberRepository, never()).save(any(Member.class));
    }

    @Test
    void deleteMemberWithActiveBorrowingThrowsBusinessRuleException() {
        Member member = existingMember();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(borrowRecordRepository.existsByMemberIdAndStatus(1L, BorrowStatus.BORROWED)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> memberService.deleteMember(1L));

        verify(memberRepository, never()).delete(any(Member.class));
    }

    @Test
    void deleteMemberWithHistoryOnlyThrowsBusinessRuleException() {
        Member member = existingMember();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(borrowRecordRepository.existsByMemberIdAndStatus(1L, BorrowStatus.BORROWED)).thenReturn(false);
        when(borrowRecordRepository.existsByMemberId(1L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> memberService.deleteMember(1L));

        verify(memberRepository, never()).delete(any(Member.class));
    }

    @Test
    void deleteMemberWithoutRecordsDeletesMember() {
        Member member = existingMember();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(borrowRecordRepository.existsByMemberIdAndStatus(1L, BorrowStatus.BORROWED)).thenReturn(false);
        when(borrowRecordRepository.existsByMemberId(1L)).thenReturn(false);

        memberService.deleteMember(1L);

        verify(memberRepository).delete(member);
    }

    private Member existingMember() {
        return new Member(1L, "Alex Reader", "alex@example.com", "M-1", null, null);
    }
}
