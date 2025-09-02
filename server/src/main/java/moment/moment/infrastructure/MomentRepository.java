package moment.moment.infrastructure;

import moment.moment.domain.Moment;
import moment.moment.domain.WriteType;
import moment.user.domain.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MomentRepository extends JpaRepository<Moment, Long> {

    @Query("""
            SELECT m FROM moments m
            WHERE m.momenter = :momenter
            ORDER BY m.createdAt DESC, m.id DESC
            """)
    List<Moment> findMyMomentFirstPage(@Param("momenter") User momenter, Pageable pageable);

    @Query("""
            SELECT m FROM moments m
            WHERE m.momenter = :momenter AND (m.createdAt < :cursorTime OR (m.createdAt = :cursorTime AND m.id < :cursorId))
            ORDER BY m.createdAt DESC, m.id DESC
            """)
    List<Moment> findMyMomentsNextPage(@Param("momenter") User momenter,
                                       @Param("cursorTime") LocalDateTime cursorDateTime,
                                       @Param("cursorId") Long cursorId,
                                       Pageable pageable);

    int countByMomenterAndWriteTypeAndCreatedAtBetween(
            User user,
            WriteType writeType,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );

    @Query("""
    SELECT m FROM moments m
    WHERE m.momenter <> :user
      AND NOT EXISTS (
          SELECT 1 FROM comments c
          WHERE c.moment = m
            AND c.commenter = :user
      )
      AND m.createdAt >= :someDaysAgo
    """)
    List<Moment> findCommentableMoments(@Param("user") User user,
                                        @Param("someDaysAgo") LocalDateTime someDaysAgo);

    @Query(value = """
    SELECT * FROM moments m
    WHERE m.momenter_id <> :userId
      AND m.deleted_at IS NULL
      AND NOT EXISTS (
          SELECT 1 FROM comments c
          WHERE c.moment_id = m.id
            AND c.commenter_id = :userId
      )
      AND m.created_at >= :someDaysAgo
      AND m.keywords IS NOT NULL
      AND REGEXP_LIKE(m.keywords, :keywordRegex)
    """, nativeQuery = true)
    List<Moment> findCommentableMomentsByInterests(@Param("userId") Long userId,
                                                   @Param("someDaysAgo") LocalDateTime someDaysAgo,
                                                   @Param("keywordRegex") String keywordRegex);

    List<Moment> findByMomenterAndCreatedAtAfter(User user, LocalDateTime startOfDay);
}
