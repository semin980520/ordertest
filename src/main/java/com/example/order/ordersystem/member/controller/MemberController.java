package com.example.order.ordersystem.member.controller;

import com.example.order.ordersystem.common.auth.JwtTokenProvider;
import com.example.order.ordersystem.member.domain.Member;
import com.example.order.ordersystem.member.dtos.*;
import com.example.order.ordersystem.member.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class MemberController {

    private final MemberService memberService;
    private final JwtTokenProvider jwtTokenProvider;
    @Autowired
    public MemberController(MemberService memberService, JwtTokenProvider jwtTokenProvider) {
        this.memberService = memberService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @PostMapping("/member/create")
    public Long create(@RequestBody MemberCreateDto dto){

        return memberService.save(dto);
    }
    @PostMapping("/member/login")
    public TokenReturnDto login(@RequestBody MemberLoginDto dto){
        Member member = memberService.login(dto);
        String accessToken = jwtTokenProvider.createToken(member);
        String refreshToken = null;
        return TokenReturnDto.builder() // TokenReturnDto 만들어 at, rt 함께 리턴
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
    @GetMapping("/member/list")
    @PreAuthorize("hasRole('ADMIN')") //@EnableMethodSecurity 어노테이션 SecurityConfig에 함께 사용
    public List<MemberListDto> findAll(){
        List<MemberListDto> dto = memberService.findAll();
        return dto;
    }
    @GetMapping("/member/myinfo")
    public MemberDetailDto myInfo() {
        MemberDetailDto dto = memberService.myInfo();
        return dto;
    }
    @GetMapping("/member/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MemberDetailDto findById(@PathVariable Long id){
        MemberDetailDto dto = memberService.findById(id);
        return dto;
    }

}
