
    create sequence quizz_SEQ start with 1 increment by 50;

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
