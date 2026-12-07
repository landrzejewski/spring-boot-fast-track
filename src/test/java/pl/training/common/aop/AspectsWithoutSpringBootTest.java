package pl.training.common.aop;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import pl.training.common.annotations.MinLength;
import pl.training.common.annotations.Retry;
import pl.training.common.annotations.Timer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringJUnitConfig(AspectsWithoutSpringBootTest.Config.class)
@ExtendWith(OutputCaptureExtension.class)
class AspectsWithoutSpringBootTest {

    @Configuration
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    static class Config {

        @Bean
        RetryAspect retryAspect() {
            return new RetryAspect();
        }

        @Bean
        TimerAspect timerAspect() {
            return new TimerAspect();
        }

        @Bean
        MinLengthAspect minLengthAspect() {
            return new MinLengthAspect();
        }

        @Bean
        Operations operations() {
            return new Operations();
        }

    }

    static class Operations {

        private int attempts;

        @Timer
        public String timed() {
            return "done";
        }

        @Retry(attempts = 2)
        public int failingTwice() {
            attempts++;
            throw new IllegalStateException("failure " + attempts);
        }

        public String validated(@MinLength(3) final String value) {
            return value;
        }

        public int attempts() {
            return attempts;
        }

    }

    @Autowired
    private Operations operations;

    @Test
    void only_selected_aspects_are_applied_in_minimal_context() {
        assertThat(AopUtils.isAopProxy(operations)).isTrue();
        assertThat(AopUtils.isCglibProxy(operations)).isTrue();
    }

    @Test
    void execution_time_is_logged(final CapturedOutput output) {
        operations.timed();

        assertThat(output).contains("Operations.timed()").contains("took");
    }

    @Test
    void last_failure_is_rethrown_after_all_attempts() {
        assertThatThrownBy(operations::failingTwice).hasMessage("failure 2");
    }

    @Test
    void argument_is_validated_before_invocation() {
        assertThatThrownBy(() -> operations.validated("ab")).isInstanceOf(IllegalArgumentException.class);
    }

}
