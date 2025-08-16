package uz.tuit.tenzorsoft.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uz.tuit.tenzorsoft.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Long> {

    @Query("from Product p where p.isActive")
    List<Product> findAllAndIsActiveTrue();

    @Query("from Product p where p.isActive and p.id =:id")
    Optional<Product> findByIdAndIsActiveTrue(Long id);

    List<Product> searchProductByCategoryIgnoreCaseAndNameIgnoreCase(String category, String name);
}
