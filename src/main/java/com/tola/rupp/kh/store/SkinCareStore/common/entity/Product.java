package com.tola.rupp.kh.store.SkinCareStore.common.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@NamedEntityGraph(
        name = "Product.withRelations",
        attributeNodes = {
                @NamedAttributeNode("category"),
                @NamedAttributeNode("brand"),
                @NamedAttributeNode("colour")}
)
@Table(name = "tbl_products", uniqueConstraints = {@UniqueConstraint(columnNames = {"brand_id","category_id","colour_id"})})
@Getter
@Setter
public class Product extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "product_id")
    private UUID id;

    @Column(name = "product_name",unique = true)
    private String name;

    @Column(unique = true,name = "bar_code")
    private String barcode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "colour_id")
    private Colour colour;

    @Column(length = 50, nullable = false,columnDefinition = "TEXT",name = "description")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id")
    private Brand brand;

    @Column(name = "available_stock")
    private Integer availableStock;

    @Column(name = "sale_price")
    private BigDecimal salePrice;

    @Column(length = 50, name = "discount_price")
    private BigDecimal discountPrice;

    @Column(name = "image_url")
    private String thumbnail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
}
