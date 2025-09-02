package moment.userInterest.infrastructure;

import kr.co.shineware.nlp.komoran.constant.DEFAULT_MODEL;
import kr.co.shineware.nlp.komoran.core.Komoran;
import kr.co.shineware.nlp.komoran.model.KomoranResult;
import moment.userInterest.applicatioin.KeywordExtractor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KomoranKeywordExtractor implements KeywordExtractor {

    private final Komoran komoran;

    public KomoranKeywordExtractor() {
        this.komoran = new Komoran(DEFAULT_MODEL.LIGHT);
    }

    public List<String> execute(String text) {
        KomoranResult result = komoran.analyze(text);
        return result.getNouns();
    }
}
