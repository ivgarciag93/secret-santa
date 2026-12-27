create table raffle (
    raffle_id            bigint generated always as identity primary key,
    name                 varchar(100)                            not null,
    raffle_date          date                                    not null,
    creation_date        timestamp(0) with time zone             not null,
    place                varchar(100)                            not null,
    max_amount           numeric(6,2)                            not null
);

create table secret_santa (
    raffle_id            bigint                                  not null,
    person_id            bigint                                  not null,
    name                 varchar(100)                            not null,
    email                varchar(100)                            not null,
    friend_id            bigint                                  not null,
    primary key(raffle_id, person_id)
);