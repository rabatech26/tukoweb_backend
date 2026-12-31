package tz.tuko;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UpdateRepository extends JpaRepository<UpdateArticle, String> {
    List<UpdateArticle> findAllByOrderBySlugAsc();
}
