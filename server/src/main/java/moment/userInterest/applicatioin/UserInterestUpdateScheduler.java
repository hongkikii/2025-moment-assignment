package moment.userInterest.applicatioin;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import moment.user.domain.User;
import moment.user.infrastructure.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserInterestUpdateScheduler {

    private final UserRepository userRepository;
    private final UserInterestService userInterestService;

    /**
     * cron = "초 분 시 일 월 요일"
     */
    @Scheduled(cron = "10 * * * * *")
    public void runDailyInterestAnalysis() {
        log.info("Start daily user interest analysis batch job.");

        List<User> allUsers = userRepository.findAll();
        for (User user : allUsers) {
            try {
                userInterestService.analyzeAndSaveInterests(user.getId());
                log.debug("Successfully analyzed interests for user: {}", user.getId());
            }
            catch (Exception e) {
                log.error("Failed to analyze interests for user: {}", user.getId(), e);
            }
        }

        log.info("Finished daily user interest analysis batch job. Total users processed: {}", allUsers.size());
    }
}
