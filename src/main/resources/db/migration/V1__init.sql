create sequence top_up_seq start with 1 increment by 50;
create sequence transfer_seq start with 1 increment by 50;
create sequence user_seq start with 1 increment by 50;
create sequence wallet_ledger_seq start with 1 increment by 50;
create sequence wallet_seq start with 1 increment by 50;
create table idempotency_key
(
    transaction_code uuid,
    idempotency_key  varchar(255) not null,
    primary key (idempotency_key)
);
create table tranasaction_top_up
(
    amount           numeric(38, 2),
    id               bigint       not null,
    transfer_time    timestamp(6) not null,
    wallet           bigint       not null,
    transaction_code uuid,
    primary key (id)
);
create table tranasaction_transfer
(
    amount           numeric(38, 2),
    from_wallet      bigint       not null,
    id               bigint       not null,
    to_wallet        bigint       not null,
    transfer_time    timestamp(6) not null,
    transaction_code uuid,
    primary key (id)
);
create table users
(
    id           bigint       not null,
    key_clock_id varchar(255) not null unique,
    name         varchar(255),
    primary key (id)
);
create table wallet
(
    balance   numeric(38, 2) not null,
    id        bigint         not null,
    owner_id  bigint unique,
    version   timestamp(6),
    public_id uuid           not null unique,
    name      varchar(255)   not null,
    primary key (id)
);
create table wallet_ledger
(
    balance_after    numeric(38, 2) not null,
    ledger_direction integer        not null check ((ledger_direction in (0, 1))),
    created_at       timestamp(6)   not null,
    id               bigint         not null,
    wallet_id        bigint         not null,
    primary key (id)
);
alter table if exists tranasaction_top_up add constraint FKoe774ak15tjvjfs211u539l2d foreign key (wallet) references wallet;
alter table if exists tranasaction_transfer add constraint FKpbd32t8emmha1hxowhwd8ws95 foreign key (from_wallet) references wallet;
alter table if exists tranasaction_transfer add constraint FKqwqilf34ys5uln6vs3ygywf3h foreign key (to_wallet) references wallet;
alter table if exists wallet add constraint FKci3xwvetp9vwq6f4ycr4n3umb foreign key (owner_id) references users;
alter table if exists wallet_ledger add constraint FK6ao2mofk947uhiavftv0fr8dh foreign key (wallet_id) references wallet;
create index ix_topup_wallet on transaction_top_up (wallet);
create index ix_transfer_from on transaction_transfer (from_wallet);
create index ix_transfer_to on transaction_transfer (to_wallet);
create index ix_ledger_wallet on wallet_ledger (wallet_id);
create index ix_topup_time on transaction_top_up (transfer_time);
create index ix_transfer_time on transaction_transfer (transfer_time);
