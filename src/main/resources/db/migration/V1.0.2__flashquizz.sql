alter table if exists question
    add column media_type varchar(255);

alter table question
alter column question_text type varchar(1700);