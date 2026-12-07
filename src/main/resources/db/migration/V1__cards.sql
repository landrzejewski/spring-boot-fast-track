create table cards
(
    id            varchar(36)    not null primary key,
    number        varchar(19)    not null unique,
    expiration    date           not null,
    currency_code varchar(3)     not null,
    balance       numeric(19, 2) not null,
    version       bigint         not null
);

create table transactions
(
    id            varchar(36)                 not null primary key,
    card_id       varchar(36)                 not null references cards (id),
    registered_at timestamp(6) with time zone not null,
    amount        numeric(19, 2)              not null,
    currency_code varchar(3)                  not null,
    type          varchar(10)                 not null
);
