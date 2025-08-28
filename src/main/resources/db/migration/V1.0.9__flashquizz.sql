alter table if exists game_question
  alter column begin_date type timestamp(6) using begin_date::timestamp(6);

alter table if exists game_response
  alter column response_time type timestamp(6) using response_time::timestamp(6);

alter table if exists game_response
  add column if not exists points integer not null default 0;