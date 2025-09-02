package moment.userInterest.infrastructure;

import moment.user.domain.User;
import moment.userInterest.domain.UserInterest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserInterestRepository extends JpaRepository<UserInterest, Long> {
    Optional<UserInterest> findByUserAndKeyword(User user, String keyword);

    List<UserInterest> findByUser(User user);
}
