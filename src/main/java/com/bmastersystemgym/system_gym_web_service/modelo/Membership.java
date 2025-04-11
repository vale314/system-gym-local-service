package com.bmastersystemgym.system_gym_web_service.modelo;

import jakarta.persistence.*;
        import lombok.*;

        import java.math.BigDecimal;
import java.sql.Date;

@Entity
@Table(name = "memberships")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Membership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "membership_id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private MembershipType type;

    @Column(name = "start_date", nullable = false)
    private Date startDate;

    @Column(name = "end_date", nullable = false)
    private Date endDate;

    @Column(name = "price", nullable = false)
    private BigDecimal price;
}

enum MembershipType {
    MONTHLY, QUARTERLY, ANNUAL
}

