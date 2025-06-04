
create sequence game_SEQ start with 1 increment by 50;
create sequence game_question_SEQ start with 1 increment by 50;

create table game (
                      id bigint not null,
                      code varchar(255) not null,
                      started_date timestamp(6),
                      finished_date timestamp(6),
                      question_order bigint not null,
                      created_date timestamp(6) not null,
                      quizz_id bigint not null,
                      primary key (id)
);

create table game_question (
                       id bigint not null,
                       begin_date timestamp(6),
                       order_num bigint,
                       game_id bigint not null,
                       question_id bigint not null,
                       primary key (id)
);

alter table if exists game
    add constraint FK_game_quizz
    foreign key (quizz_id)
    references quizz
    on delete cascade;

alter table if exists game_question
    add constraint FK_gamequestion_game
    foreign key (game_id)
    references game
    on delete cascade;

alter table if exists game_question
    add constraint FK_gamequestion_question
    foreign key (question_id)
    references question
    on delete cascade;