package com.flexisaf.booklending.service;

import com.flexisaf.booklending.dto.request.MemberRequest;
import com.flexisaf.booklending.dto.response.MemberResponse;
import com.flexisaf.booklending.entity.BorrowStatus;
import com.flexisaf.booklending.entity.Member;
import com.flexisaf.booklending.exception.BusinessRuleException;
import com.flexisaf.booklending.exception.ResourceNotFoundException;
import com.flexisaf.booklending.repository.BorrowRecordRepository;
import com.flexisaf.booklending.repository.MemberRepository;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    public MemberService(MemberRepository memberRepository, BorrowRecordRepository borrowRecordRepository) {
        this.memberRepository = memberRepository;
        this.borrowRecordRepository = borrowRecordRepository;
    }

    public MemberResponse registerMember(MemberRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("A member with this email already exists.");
        }
        if (memberRepository.existsByMemberNumber(request.getMemberNumber())) {
            throw new BusinessRuleException("A member with this member number already exists.");
        }

        Member member = new Member();
        member.setFullName(request.getFullName());
        member.setEmail(request.getEmail());
        member.setMemberNumber(request.getMemberNumber());
        return MemberResponse.fromEntity(memberRepository.save(member));
    }

    public Page<MemberResponse> getAllMembers(Pageable pageable) {
        return memberRepository.findAll(pageable).map(MemberResponse::fromEntity);
    }

    public MemberResponse getMemberById(Long id) {
        return MemberResponse.fromEntity(findMemberById(id));
    }

    @Transactional
    public MemberResponse updateMember(Long id, MemberRequest request) {
        Member member = findMemberById(id);

        memberRepository.findByEmail(request.getEmail())
                .filter(existingMember -> !Objects.equals(existingMember.getId(), member.getId()))
                .ifPresent(existingMember -> {
                    throw new BusinessRuleException("A member with this email already exists.");
                });

        memberRepository.findByMemberNumber(request.getMemberNumber())
                .filter(existingMember -> !Objects.equals(existingMember.getId(), member.getId()))
                .ifPresent(existingMember -> {
                    throw new BusinessRuleException("A member with this member number already exists.");
                });

        member.setFullName(request.getFullName());
        member.setEmail(request.getEmail());
        member.setMemberNumber(request.getMemberNumber());
        return MemberResponse.fromEntity(memberRepository.save(member));
    }

    public void deleteMember(Long id) {
        Member member = findMemberById(id);
        if (borrowRecordRepository.existsByMemberIdAndStatus(id, BorrowStatus.BORROWED)) {
            throw new BusinessRuleException("Cannot delete a member with active borrowing records.");
        }
        if (borrowRecordRepository.existsByMemberId(id)) {
            throw new BusinessRuleException("Cannot delete a member who has borrowing history.");
        }
        memberRepository.delete(member);
    }

    private Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + id));
    }
}
