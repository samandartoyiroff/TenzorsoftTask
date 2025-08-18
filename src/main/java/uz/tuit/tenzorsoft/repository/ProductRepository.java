package uz.tuit.tenzorsoft.repository;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.tuit.tenzorsoft.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Long> {

    @Query("from Product p where p.isActive")
    Page<Product> findAllAndIsActiveTrue(PageRequest pageRequest);

    @Query("from Product p where p.isActive and p.id =:id")
    Optional<Product> findByIdAndIsActiveTrue(Long id);
    @Query(value = """
           SELECT * FROM product p
           WHERE (:category IS NULL OR p.category = :category OR p.category ILIKE CONCAT('%', :category, '%'))
           AND (:name IS NULL OR p.name ILIKE CONCAT('%', :name, '%'))
           """, nativeQuery = true)
    List<Product> searchProduct(@Param("category") String category, @Param("name") String name);

    Optional<Product> findByName(@NotBlank(message = "name cannot be blank") String name);

}
