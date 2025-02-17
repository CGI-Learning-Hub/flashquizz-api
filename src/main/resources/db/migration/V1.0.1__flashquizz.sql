create sequence choice_SEQ start with 1 increment by 50;

create table choice
(
    id          bigint       not null,
    question_id bigint       not null,
    title       varchar(255) not null,
    is_correct  boolean      not null,
    primary key (id)
);


alter table if exists choice
    add constraint FKiyouge03ev5tbesn70iofwubp
    foreign key (question_id)
    references question
    on delete cascade;

alter table if exists question
    rename column media to media_file;

alter table if exists question
    add column media_link varchar(255);