package br.com.danilo.fintechecosystem.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.danilo.fintechecosystem.shared.domain.DomainException;
import br.com.danilo.fintechecosystem.shared.domain.Money;
import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void shouldApplyBankersRoundingForMoneyScale() {
        Money money = Money.brl(new BigDecimal("10.005"));

        assertThat(money.amount()).isEqualByComparingTo("10.00");
    }

    @Test
    void shouldRejectOperationsWithDifferentCurrencies() {
        Money brl = Money.brl(new BigDecimal("10.00"));
        Money usd = new Money(new BigDecimal("10.00"), Currency.getInstance("USD"));

        assertThatThrownBy(() -> brl.plus(usd))
                .isInstanceOf(DomainException.class)
                .hasMessage("Money operations require the same currency");
    }
}
