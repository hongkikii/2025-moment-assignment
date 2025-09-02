package moment.userInterest.applicatioin;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import moment.comment.domain.Comment;
import moment.comment.infrastructure.CommentRepository;
import moment.moment.domain.Moment;
import moment.moment.infrastructure.MomentRepository;
import moment.user.application.UserQueryService;
import moment.user.domain.User;
import moment.userInterest.domain.UserInterest;
import moment.userInterest.infrastructure.UserInterestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
@Transactional
@RequiredArgsConstructor
public class UserInterestService {

    private final UserQueryService userQueryService;
    private final MomentRepository momentRepository;
    private final CommentRepository commentRepository;
    private final UserInterestRepository userInterestRepository;
    private final KeywordExtractor keywordExtractor;

    private static final double CONTENT_SCORE = 1.0;

    public void analyzeAndSaveInterests(Long userId) {
        User user = userQueryService.getUserById(userId);

        Map<String, Double> keywordScores = new HashMap<>();

        LocalDateTime today = LocalDate.now().atStartOfDay();
        List<Moment> userMoments = momentRepository.findByMomenterAndCreatedAtAfter(user, today);
        List<Comment> userComments = commentRepository.findByCommenterAndCreatedAtAfter(user, today);

        Stream<String> selfContentStream = Stream.concat(
                userMoments.stream().map(Moment::getContent),
                userComments.stream().map(Comment::getContent)
        );
        selfContentStream.flatMap(content -> keywordExtractor.execute(content).stream())
                .forEach(keyword -> keywordScores.merge(keyword, CONTENT_SCORE, Double::sum));

        keywordScores.forEach((keyword, score) -> {
            UserInterest userInterest = userInterestRepository.findByUserAndKeyword(user, keyword)
                    .orElseGet(() -> UserInterest.builder()
                            .user(user)
                            .keyword(keyword)
                            .score(0.0)
                            .build());
            userInterest.addScore(score);
            userInterestRepository.save(userInterest);
        });
    }

    public void saveKeywords(Moment moment) {
        List<String> keywords = keywordExtractor.execute(moment.getContent());
        if (!keywords.isEmpty()) {
            moment.setKeywords(String.join(",", keywords));
            User momenter = moment.getMomenter();
            for (String keyword : keywords) {
                UserInterest userInterest = userInterestRepository.findByUserAndKeyword(momenter, keyword)
                        .orElse(UserInterest.builder()
                                .user(momenter)
                                .keyword(keyword)
                                .score(0)
                                .build());
                userInterest.addScore(1.0);
                userInterestRepository.save(userInterest);
            }
        }
    }
}
