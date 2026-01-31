package in.programing.architecture_website.achievement;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {

	List<Achievement> findAllByOrderByIdDesc();
}