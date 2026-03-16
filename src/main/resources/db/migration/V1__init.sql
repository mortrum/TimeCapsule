create table app_user (
                          id uuid primary key,
                          email varchar(320) not null unique,
                          created_at timestamptz not null default now()
);

create table profile (
                         user_id uuid primary key references app_user(id) on delete cascade,
                         display_name varchar(120) not null,
                         created_at timestamptz not null default now(),
                         updated_at timestamptz not null default now(),
                         timezone varchar(64),
                         language varchar(16),
                         avatar_key varchar(255)
);

create table location (
                          id uuid primary key,
                          name varchar(200) not null,
                          address varchar(255),
                          city varchar(120),
                          country varchar(120),
                          latitude numeric(9,6),
                          longitude numeric(9,6),
                          constraint chk_lat check (latitude is null or (latitude >= -90 and latitude <= 90)),
                          constraint chk_lon check (longitude is null or (longitude >= -180 and longitude <= 180))
);

create table memory (
                        id uuid primary key,
                        user_id uuid not null references app_user(id) on delete cascade,
                        title varchar(200) not null,
                        description text,
                        happened_at timestamptz not null,
                        mood varchar(16) not null,
                        created_at timestamptz not null default now(),
                        updated_at timestamptz not null default now(),
                        location_id uuid references location(id) on delete set null,
                        constraint chk_mood check (mood in ('POSITIVE','NEUTRAL','NEGATIVE'))
);

create index ix_memory_user_happened on memory(user_id, happened_at desc);

create table media_file (
                            id uuid primary key,
                            memory_id uuid not null references memory(id) on delete cascade,
                            type varchar(16) not null,
                            storage_key varchar(512) not null,
                            mime_type varchar(127) not null,
                            byte_size bigint not null,
                            created_at timestamptz not null default now(),
                            captured_at timestamptz,
                            width int,
                            height int,
                            constraint chk_media_type check (type in ('IMAGE','VIDEO','AUDIO','FILE')),
                            constraint chk_dims check ((width is null and height is null) or (width > 0 and height > 0))
);

create index ix_media_memory on media_file(memory_id);

create table tag (
                     id uuid primary key,
                     user_id uuid not null references app_user(id) on delete cascade,
                     name varchar(80) not null
);

create unique index ux_tag_user_name_ci on tag(user_id, lower(name));

create table memory_tag (
                            memory_id uuid not null references memory(id) on delete cascade,
                            tag_id uuid not null references tag(id) on delete cascade,
                            primary key (memory_id, tag_id)
);