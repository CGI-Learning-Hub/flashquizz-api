
    create sequence question_SEQ start with 1 increment by 50;

    create sequence quizz_SEQ start with 1 increment by 50;

    create sequence question_response_SEQ start with 1 increment by 50;

    create table question_response (
        id bigint not null,
        question_id bigint not null,
        title varchar(255) not null,
        is_correct boolean not null,
        primary key (id)
    );

    create table question (
        points boolean not null,
        poll boolean not null,
        type smallint not null check (type between 0 and 3),
        id bigint not null,
        order_num bigint not null,
        quizz_id bigint not null,
        time bigint not null,
        media_file varchar(255),
        media_link varchar(255),
        question_text varchar(255) not null,
        title varchar(255) not null,
        primary key (id)
    );

    create table quizz (
        deleted boolean not null,
        public boolean not null,
        creation_date timestamp(6) not null,
        id bigint not null,
        modification_date timestamp(6) not null,
        author_id varchar(255) not null,
        display_ranking varchar(255) not null check (display_ranking in ('NEVER','END','EVERYTIME')),
        image varchar(255) not null,
        nb_winners_displayed varchar(255) not null check (nb_winners_displayed in ('THREE','FIVE','TEN','ALL')),
        title varchar(255) not null,
        primary key (id)
    );

    alter table if exists question 
       add constraint FKhr4c9mew80p18e985m58llxov 
       foreign key (quizz_id) 
       references quizz 
       on delete cascade;

    alter table if exists question_response
        add constraint FKiyouge03ev5tbesn70iofwubp
        foreign key (question_id)
        references question
        on delete cascade;