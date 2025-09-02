package moment.moment.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import moment.moment.domain.Moment;

@Schema(description = "코멘트를 달 수 있는 모멘트 리스트 응답")
public record CommentableMomentsResponse(List<CommentableMomentResponse> commentableMoments) {

    public static CommentableMomentsResponse from(List<Moment> commentableMoments) {
        return new CommentableMomentsResponse(commentableMoments.stream()
                .map(CommentableMomentResponse::from)
                .toList());
    }
}
