package pl.training.common.aop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import pl.training.common.annotations.Atomic;
import pl.training.common.annotations.Cacheable;
import pl.training.common.annotations.MinLength;
import pl.training.common.annotations.Retry;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class AspectsTest {

    // Bean jest proxy (CGLIB) - stan odczytujemy przez metody, nie pola (pola proxy są puste)
    static class Operations {

        private final List<Boolean> transactionActive = new ArrayList<>();
        private int attempts;
        private int invocations;

        public List<Boolean> transactionActive() {
            return transactionActive;
        }

        public int attempts() {
            return attempts;
        }

        public int invocations() {
            return invocations;
        }

        public void reset() {
            transactionActive.clear();
            attempts = 0;
            invocations = 0;
        }

        @Atomic
        public void atomic() {
            transactionActive.add(TransactionSynchronizationManager.isActualTransactionActive());
        }

        public void plain() {
            transactionActive.add(TransactionSynchronizationManager.isActualTransactionActive());
        }

        // każda próba w osobnej transakcji, bo RetryAspect jest bardziej zewnętrzny niż AtomicAspect
        @Retry(attempts = 3)
        @Atomic
        public String flaky() {
            transactionActive.add(TransactionSynchronizationManager.isActualTransactionActive());
            if (++attempts < 3) {
                throw new IllegalStateException("temporary failure");
            }
            return "ok";
        }

        @Retry(attempts = 5, on = IllegalStateException.class)
        public void notRetryable() {
            attempts++;
            throw new IllegalArgumentException("permanent failure");
        }

        @Cacheable("test")
        public String cached(final String key) {
            invocations++;
            return key.toUpperCase();
        }

        public String validated(@MinLength(3) final String value) {
            return value;
        }

    }

    @TestConfiguration
    static class Config {

        @Bean
        Operations operations() {
            return new Operations();
        }

    }

    @Autowired
    private Operations operations;

    @BeforeEach
    void beforeEach() {
        operations.reset();
    }

    @Test
    void bean_with_aspects_is_a_proxy() {
        assertThat(AopUtils.isAopProxy(operations)).isTrue();
    }

    @Test
    void atomic_method_runs_in_transaction() {
        operations.atomic();
        operations.plain();

        assertThat(operations.transactionActive()).containsExactly(true, false);
    }

    @Test
    void failed_attempts_are_retried() {
        assertThat(operations.flaky()).isEqualTo("ok");
        assertThat(operations.attempts()).isEqualTo(3);
        assertThat(operations.transactionActive()).containsOnly(true);
    }

    @Test
    void only_configured_exceptions_are_retried() {
        assertThatThrownBy(operations::notRetryable).isInstanceOf(IllegalArgumentException.class);
        assertThat(operations.attempts()).isEqualTo(1);
    }

    @Test
    void cached_result_is_returned_without_invoking_method() {
        assertThat(operations.cached("a")).isEqualTo("A");
        assertThat(operations.cached("a")).isEqualTo("A");
        assertThat(operations.cached("b")).isEqualTo("B");

        assertThat(operations.invocations()).isEqualTo(2);
    }

    @Test
    void too_short_argument_is_rejected_before_method_call() {
        assertThat(operations.validated("abc")).isEqualTo("abc");
        assertThatThrownBy(() -> operations.validated("ab")).isInstanceOf(IllegalArgumentException.class);
    }

}
