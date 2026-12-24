package com.facet.api.user.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idx;
    private String email;
    private String name;
    @Setter

    private String password;
    @Setter
    private boolean enable;

    @ColumnDefault(value="'ROLE_USER'")
    private String role;

    /** 보유 포인트 - 내 정보를 저장할 때 옛날 값으로 덮어쓰지 않도록 저장에서 뺀다. 바꿀 때는 UserRepository.addPoint를 쓴다 */
    @Column(nullable = false, updatable = false)
    @Builder.Default
    private Integer point = 0;

    @Setter
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Setter
    @Column(length = 254)
    private String address;

    @Setter
    @Column(name = "birth_date")
    private LocalDate birthDate;
}
