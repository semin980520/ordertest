package com.example.order.ordersystem.product.controller;

import com.example.order.ordersystem.product.dtos.ProductCreateDto;
import com.example.order.ordersystem.product.dtos.ProductDetailDto;
import com.example.order.ordersystem.product.dtos.ProductListDto;
import com.example.order.ordersystem.product.dtos.ProductSearchDto;
import com.example.order.ordersystem.product.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    @PostMapping("/product/create")
    public Long create(ProductCreateDto dto, @RequestParam(value = "profileImage") MultipartFile profileImage){


        return productService.save(dto,profileImage);
    }
    @GetMapping("/product/list")
    public Page<ProductListDto> findByAll(@PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable, @ModelAttribute ProductSearchDto searchDto){
        Page<ProductListDto> dto = productService.findByAll(pageable, searchDto);

        return dto;
    }
    @GetMapping("/product/{id}")
    public ProductDetailDto findById(@PathVariable Long id){
        ProductDetailDto dto = productService.findById(id);

        return dto;
    }
}
