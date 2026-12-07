package pl.training.payments.adapters.actuator;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;
import pl.training.common.PageSpec;
import pl.training.payments.application.GetCardsUseCase;

import java.util.Map;

@Component
class CardsInfoContributor implements InfoContributor {

    private final GetCardsUseCase getCardsUseCase;

    CardsInfoContributor(final GetCardsUseCase getCardsUseCase) {
        this.getCardsUseCase = getCardsUseCase;
    }

    @Override
    public void contribute(final Info.Builder builder) {
        var cardsCount = getCardsUseCase.handle(new PageSpec(0, 1)).totalPages();
        builder.withDetail("payments", Map.of("cards", cardsCount));
    }

}
