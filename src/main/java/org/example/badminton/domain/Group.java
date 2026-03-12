package org.example.badminton.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "badminton_groups")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 전용 생성자
@AllArgsConstructor
@Builder

public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "join_code", unique = true)
    private String joinCode;

    @ManyToOne(optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
