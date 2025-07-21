create sequence game_user_SEQ start with 1 increment by 50;

create table game_user (
                           id bigint not null,
                           username varchar(255) not null,
                           color varchar(255) not null,
                           points bigint,
                           external_id varchar(255),
                           game_id bigint not null,
                           primary key (id)
);

alter table if exists game_user
    add constraint FK_gameuser_game
    foreign key (game_id)
    references game
    on delete cascade;
