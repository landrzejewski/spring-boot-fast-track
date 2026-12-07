alter table cards add column created_at timestamp(6) with time zone;
alter table cards add column updated_at timestamp(6) with time zone;

create index transactions_card_id_idx on transactions (card_id);
