package com.flexisaf.booklending.repository;

import com.flexisaf.booklending.entity.Member;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByEmail(String email);

    Optional<Member> findByMemberNumber(String memberNumber);

    boolean existsByEmail(String email);

    boolean existsByMemberNumber(String memberNumber);
}
