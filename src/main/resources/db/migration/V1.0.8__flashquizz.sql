create sequence if not exists game_response_seq
  start with 1 increment by 50;

create sequence if not exists game_response_choice_seq
  start with 1 increment by 50;

create table if not exists game_response (
    id                 bigint not null default nextval('game_response_seq'),
    game_question_id   bigint not null,
    game_user_id       bigint not null,
    response_time      timestamp(6) not null,
    primary key (id)
);

create table if not exists game_response_choice (
    id                 bigint not null default nextval('game_response_choice_seq'),
    game_response_id   bigint not null,
    choice_id          bigint not null,
    primary key (id)
);

alter sequence game_response_seq
  owned by game_response.id;

alter sequence game_response_choice_seq
  owned by game_response_choice.id;

-- contraintes de clés étrangères pour game_response
alter table if exists game_response
  drop constraint if exists fk_gameresponse_gamequestion;
alter table if exists game_response
  add constraint fk_gameresponse_gamequestion
    foreign key (game_question_id)
    references game_question(id)
    on delete cascade;

alter table if exists game_response
  drop constraint if exists fk_gameresponse_gameuser;
alter table if exists game_response
  add constraint fk_gameresponse_gameuser
    foreign key (game_user_id)
    references game_user(id)
    on delete cascade;

-- contraintes de clés étrangères pour game_response_choice
alter table if exists game_response_choice
  drop constraint if exists fk_responsechoice_response;
alter table if exists game_response_choice
  add constraint fk_responsechoice_response
    foreign key (game_response_id)
    references game_response(id)
    on delete cascade;

alter table if exists game_response_choice
  drop constraint if exists fk_responsechoice_choice;
alter table if exists game_response_choice
  add constraint fk_responsechoice_choice
    foreign key (choice_id)
    references choice(id)
    on delete cascade;
