package com.example.order.ordersystem.product.service;

import com.example.order.ordersystem.member.domain.Member;
import com.example.order.ordersystem.member.repositroy.MemberRepository;
import com.example.order.ordersystem.product.domain.Product;
import com.example.order.ordersystem.product.dtos.ProductCreateDto;
import com.example.order.ordersystem.product.dtos.ProductDetailDto;
import com.example.order.ordersystem.product.dtos.ProductListDto;
import com.example.order.ordersystem.product.dtos.ProductSearchDto;
import com.example.order.ordersystem.product.repositroy.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ProductService {
    private final ProductRepository productRepository;
    private final MemberRepository memberRepository;
    private final S3Client s3Client;
    @Value("${aws.s3.bucket1}")
    private String bucket;

    public ProductService(ProductRepository productRepository, MemberRepository memberRepository, S3Client s3Client) {
        this.productRepository = productRepository;
        this.memberRepository = memberRepository;
        this.s3Client = s3Client;
    }

    public Long save(ProductCreateDto dto, MultipartFile profileImage) {
        String email = SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();

        Member member = memberRepository.findAllByEmail(email).orElseThrow(() -> new EntityNotFoundException("이메일이 없습니다"));

        Product product = dto.toEntity(member);
        productRepository.save(product);
//        if (profileImage != null) {
//            String fileName = "product-" + product.getId() + "-profileimage-" + profileImage.getOriginalFilename();
//            PutObjectRequest request = PutObjectRequest.builder()
//                    .bucket(bucket)
//                    .key(fileName)
//                    .contentType(profileImage.getContentType())
//                    .build();
//            try {
//                s3Client.putObject(request, RequestBody.fromBytes(profileImage.getBytes()));
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//            String imgUrl = s3Client.utilities().getUrl(a -> a.bucket(bucket).key(fileName)).toExternalForm();
//            product.updatePorfileImageUrl(imgUrl);
//        }
        return product.getId();
    }
    public Page<ProductListDto> findByAll(Pageable pageable, ProductSearchDto searchDto){

        Specification<Product> specification = new Specification<Product>() {
            @Override
            public Predicate toPredicate(Root<Product> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicateList = new ArrayList<>();
                if (searchDto.getProductName() != null) {
                    predicateList.add(criteriaBuilder.like(root.get("productName"), "%" + searchDto.getProductName() + "%"));
                }
                if (searchDto.getCategory() != null) {
                    predicateList.add(criteriaBuilder.equal(root.get("category"), searchDto.getCategory()));
                }
                Predicate[] predicatesArr = new Predicate[predicateList.size()];
                for (int i = 0; i < predicatesArr.length; i++) {
                    predicatesArr[i] = predicateList.get(i);
                }
                Predicate predicate = criteriaBuilder.and(predicatesArr);

                return predicate;
            }
        };
                Page<Product> products = productRepository.findAll(specification, pageable);
                Page<ProductListDto> dto = products.map(p->ProductListDto.fromEntity(p));
                return dto;
    }

    public ProductDetailDto findById(Long id){
        Product product = productRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("상품이 없습니다"));
        ProductDetailDto dto = ProductDetailDto.fromEntity(product);

        return dto;
    }
}

