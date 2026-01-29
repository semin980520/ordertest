package com.example.order.ordersystem.order.domain;

import com.example.order.ordersystem.member.domain.Member;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Ordering {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private Order_status orderStatus;
    @CreationTimestamp
    private LocalDateTime createTime;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", foreignKey = @ForeignKey(ConstraintMode.CONSTRAINT), nullable = false)
    private Member member;
    @OneToMany(mappedBy = "ordering", cascade = CascadeType.ALL)
    private List<Ordering_details> orderingDetailsList = new ArrayList<>();

    public void addOrderingDetail(Ordering_details detail) {
        this.orderingDetailsList.add(detail);
        detail.updateOrdering(this);
    }
}
