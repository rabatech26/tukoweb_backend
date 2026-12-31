package tz.tuko;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<ProductEntry, String> {
    List<ProductEntry> findAllByPublishedTrueOrderByNameEnAsc();
    List<ProductEntry> findAllByOrderByNameEnAsc();
}
