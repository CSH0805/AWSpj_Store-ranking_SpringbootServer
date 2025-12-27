package com.example.awsfinalspringboot;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    // 특정 아이템의 투표수 세기
    long countByItemId(Long itemId);

    // 특정 IP가 특정 아이템에 투표했는지 확인
    boolean existsByItemIdAndUserIp(Long itemId, String userIp);

    // 특정 아이템의 모든 투표 가져오기
    List<Vote> findByItemId(Long itemId);
}