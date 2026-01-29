package com.example.order.ordersystem.order.dtos;


import com.example.order.ordersystem.order.domain.Ordering;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderListDto {
    private Long id;
    private String memberEmail;
    private String orderStatus;
    private List<OrderDetailDto> orderDetails;

    public static OrderListDto fromEntity(Ordering ordering, List<OrderDetailDto> orderDetails) {
        return OrderListDto.builder()
                .id(ordering.getId())
                .memberEmail(ordering.getMember().getEmail())
                .orderStatus(ordering.getOrderStatus().name())
                .orderDetails(orderDetails)
                .build();
    }

}
