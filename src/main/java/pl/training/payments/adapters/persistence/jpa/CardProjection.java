package pl.training.payments.adapters.persistence.jpa;

import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDate;

interface CardProjection {

    String getNumber();

    LocalDate getExpiration();

    @Value("#{target.number + ' (valid until ' + target.expiration + ')'}")
    String getInfo();

}
