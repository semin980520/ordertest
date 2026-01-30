package com.example.order.ordersystem.order.service;

import com.example.order.ordersystem.member.domain.Member;
import com.example.order.ordersystem.member.repositroy.MemberRepository;
import com.example.order.ordersystem.order.domain.Order_status;
import com.example.order.ordersystem.order.domain.Ordering;
import com.example.order.ordersystem.order.domain.Ordering_details;
import com.example.order.ordersystem.order.dtos.OrderCreateDto;
import com.example.order.ordersystem.order.dtos.OrderDetailDto;
import com.example.order.ordersystem.order.dtos.OrderListDto;
import com.example.order.ordersystem.order.repositroy.OrderRepository;
import com.example.order.ordersystem.product.domain.Product;
import com.example.order.ordersystem.product.repositroy.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    public OrderService(OrderRepository orderRepository, MemberRepository memberRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.memberRepository = memberRepository;
        this.productRepository = productRepository;
    }

    public Long save(List<OrderCreateDto> dtos){
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Member member = memberRepository.findAllByEmail(email).orElseThrow(() -> new EntityNotFoundException("이메일이 없습니다"));

        Ordering ordering = Ordering.builder() // 오더 객체 조립
                .member(member)
                .orderStatus(Order_status.ORDERED)
                .orderingDetailsList(new ArrayList<>()) // 리스트 초기화
                .build();

//        디테일 생성 연결
        for (OrderCreateDto dto : dtos) {
            Product product = productRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("상품이 없습니다."));

            Ordering_details detail = dto.toEntity(product, ordering);

            ordering.getOrderingDetailsList().add(detail);

        }

        return orderRepository.save(ordering).getId();
    }

    public List<OrderListDto> findAll(){
        List<Ordering> orderingList = orderRepository.findAll();
        List<OrderListDto> dto = new ArrayList<>();

        for (Ordering o : orderingList) {
            List<OrderDetailDto> detailDtos = new ArrayList<>();
            for (Ordering_details d : o.getOrderingDetailsList()) {
                detailDtos.add(OrderDetailDto.fromEntity(d));
            }

            dto.add(OrderListDto.fromEntity(o, detailDtos));
        }

        return dto;
    }
    public List<OrderListDto> myorders() {
        String email = SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString(); // 토큰에서 페이로드 값 가져와
        List<Ordering> orderingList = orderRepository.findByMemberEmail(email); // 내것만 조회
        List<OrderListDto> dto = new ArrayList<>();

        for (Ordering o : orderingList) {
            List<OrderDetailDto> detailDtos = new ArrayList<>();
            for (Ordering_details d : o.getOrderingDetailsList()) {
                detailDtos.add(OrderDetailDto.fromEntity(d));
            }
            dto.add(OrderListDto.fromEntity(o, detailDtos));
        }
        return dto;
    }
}
