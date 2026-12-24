package com.facet.api.point;

import com.facet.api.point.model.Point;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PointRepository extends JpaRepository<Point, Long> {

    /** 주문을 잠그고 가져온다 - 같은 결제가 동시에 오면 뒤에 온 요청은 앞 요청이 끝날 때까지 기다린다 */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Point p where p.idx = :idx")
    Optional<Point> findByIdWithLock(@Param("idx") Long idx);
}
