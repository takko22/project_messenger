create database if not exists messenger;
use messenger;

create table if not exists users (
                                     id int primary key auto_increment,
                                username varchar(30) not null unique,
    password varchar(100) not null,
    created_at datetime not null default current_timestamp,
    constraint chk_users_username check (char_length(username) between 3 and 30 and username regexp '^[a-zA-Z0-9_]+$'),
    constraint chk_users_password check (char_length(password) >= 4)
    );

create table if not exists rooms (
                                     id int primary key auto_increment,
                                     name varchar(30) not null unique,
    created_at datetime not null default current_timestamp,
    constraint chk_rooms_name check (char_length(name) between 2 and 30 and name = lower(name) and name regexp '^[a-z0-9-]+$')
    );

create table if not exists messages (
                                        id int primary key auto_increment,
                                        sender_id int not null,
                                        room_id int null,
                                        receiver_id int null,
                                        text varchar(500) not null,
    sent_at datetime not null default current_timestamp,
    constraint chk_messages_target check ((room_id is null) <> (receiver_id is null)),
    constraint chk_messages_text check (char_length(text) between 1 and 500),
    constraint fk_messages_sender foreign key (sender_id) references users(id) on delete restrict,
    constraint fk_messages_room foreign key (room_id) references rooms(id) on delete restrict,
    constraint fk_messages_receiver foreign key (receiver_id) references users(id) on delete restrict
    );

insert ignore into rooms (name) values ('general');

create database if not exists messenger_test;
use messenger_test;

create table if not exists users (
                                     id int primary key auto_increment,
                                     username varchar(30) not null unique,
    password varchar(100) not null,
    created_at datetime not null default current_timestamp,
    constraint chk_users_username check (char_length(username) between 3 and 30 and username regexp '^[a-zA-Z0-9_]+$'),
    constraint chk_users_password check (char_length(password) >= 4)
    );

create table if not exists rooms (
                                     id int primary key auto_increment,
                                     name varchar(30) not null unique,
    created_at datetime not null default current_timestamp,
    constraint chk_rooms_name check (char_length(name) between 2 and 30 and name = lower(name) and name regexp '^[a-z0-9-]+$')
    );

create table if not exists messages (
                                        id int primary key auto_increment,
                                        sender_id int not null,
                                        room_id int null,
                                        receiver_id int null,
                                        text varchar(500) not null,
    sent_at datetime not null default current_timestamp,
    constraint chk_messages_target check ((room_id is null) <> (receiver_id is null)),
    constraint chk_messages_text check (char_length(text) between 1 and 500),
    constraint fk_messages_sender foreign key (sender_id) references users(id) on delete restrict,
    constraint fk_messages_room foreign key (room_id) references rooms(id) on delete restrict,
    constraint fk_messages_receiver foreign key (receiver_id) references users(id) on delete restrict
    );

insert ignore into rooms (name) values ('general');