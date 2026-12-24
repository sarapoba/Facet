package com.facet.api.user;

import com.facet.api.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    /** 포인트를 DB가 직접 더한다 - 읽어서 더한 뒤 저장하면 동시에 온 다른 충전을 지워 버린다 */
    @Modifying
    @Query("update User u set u.point = u.point + :amount where u.idx = :idx")
    int addPoint(@Param("idx") Long idx, @Param("amount") int amount);
}
