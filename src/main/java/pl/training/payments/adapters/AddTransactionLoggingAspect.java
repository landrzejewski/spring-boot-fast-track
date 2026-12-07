package pl.training.payments.adapters;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pl.training.common.aop.AspectOrder;
import pl.training.payments.application.AddTransactionCommand;
import pl.training.payments.domain.DomainException;
import pl.training.payments.domain.TransactionId;

@Aspect
@Component
@Order(AspectOrder.LOGGING)
public class AddTransactionLoggingAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(AddTransactionLoggingAspect.class);

    // @Pointcut("execution(* pl.training.payments.app*.*TransactionService.han*(..))")
    // @Pointcut("execution(pl.training.payments.domain.TransactionId pl.training.payments.application.AddTransactionService.handle(pl.training.payments.application.AddTransactionCommand))")
    // @Pointcut("bean(addTransactionUseCase)")
    @Pointcut("@annotation(pl.training.common.annotations.Loggable)")
    void addTransaction() {
    }

    @Before(value = "addTransaction() && args(command)", argNames = "joinPoint,command")
    public void beforeAddTransaction(final JoinPoint joinPoint, final AddTransactionCommand command) {
        LOGGER.info("----------------------------- Transaction start -----------------------------");
        LOGGER.info("{}: card {}, {} {}", joinPoint.getSignature().toShortString(), command.cardNumber().value(),
                command.type(), command.value());
    }

    @AfterReturning(value = "addTransaction()", returning = "transactionId")
    public void onSuccess(final TransactionId transactionId) {
        LOGGER.info("Transaction {} successfully completed", transactionId.value());
    }

    @AfterThrowing(value = "addTransaction()", throwing = "exception")
    public void onDomainFailure(final DomainException exception) {
        LOGGER.info("Transaction rejected: {}", exception.getMessage());
    }

    @After("addTransaction()")
    public void afterAddTransaction() {
        LOGGER.info("------------------------------ Transaction end ------------------------------");
    }

}
