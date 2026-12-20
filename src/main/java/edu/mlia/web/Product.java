package edu.mlia.web;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="catalogue_product")
public class Product {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Column(nullable=false,unique=true) private String sku;
    @Column(nullable=false,precision=14,scale=2) private BigDecimal price;
    public Product() {}
    public Long getId(){ return id; }
    public String getName(){ return name; }
    public void setName(String name){ this.name=name; }
    public String getSku(){ return sku; }
    public void setSku(String sku){ this.sku=sku; }
    public BigDecimal getPrice(){ return price; }
    public void setPrice(BigDecimal price){ this.price=price; }
}
