-- HALA MANOPLY: Supabase room-system foundation
-- Apply through Supabase SQL Editor or Supabase CLI migrations.
-- Client-side app must NEVER contain the service_role key.

create extension if not exists pgcrypto with schema extensions;

create table if not exists public.rooms (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete restrict,
  name text not null check (char_length(name) between 2 and 40),
  description text not null default '' check (char_length(description) <= 500),
  is_public boolean not null default true,
  is_locked boolean not null default false,
  cover_path text,
  mic_capacity smallint not null default 10 check (mic_capacity between 10 and 30),
  room_level integer not null default 1 check (room_level >= 1),
  room_xp bigint not null default 0 check (room_xp >= 0),
  settings jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.room_members (
  room_id uuid not null references public.rooms(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  role text not null default 'member' check (role in ('owner','moderator','member')),
  mic_state text not null default 'off' check (mic_state in ('off','on','muted','blocked')),
  joined_at timestamptz not null default now(),
  last_seen_at timestamptz not null default now(),
  primary key (room_id, user_id)
);

create table if not exists public.room_messages (
  id bigint generated always as identity primary key,
  room_id uuid not null references public.rooms(id) on delete cascade,
  sender_id uuid not null references auth.users(id) on delete cascade,
  body text not null check (char_length(body) between 1 and 1000),
  created_at timestamptz not null default now()
);

create table if not exists public.room_moderation_logs (
  id bigint generated always as identity primary key,
  room_id uuid not null references public.rooms(id) on delete cascade,
  actor_id uuid references auth.users(id) on delete set null,
  target_user_id uuid references auth.users(id) on delete set null,
  action text not null,
  details jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now()
);

create table if not exists public.room_gift_events (
  id uuid primary key default gen_random_uuid(),
  room_id uuid not null references public.rooms(id) on delete cascade,
  sender_id uuid not null references auth.users(id) on delete restrict,
  recipient_id uuid references auth.users(id) on delete set null,
  gift_code text not null,
  quantity integer not null default 1 check (quantity between 1 and 100),
  created_at timestamptz not null default now()
);

create table if not exists public.room_secrets (
  room_id uuid primary key references public.rooms(id) on delete cascade,
  password_hash text not null,
  updated_at timestamptz not null default now()
);

create index if not exists room_members_user_idx on public.room_members(user_id);
create index if not exists room_messages_room_created_idx on public.room_messages(room_id, created_at desc);
create index if not exists room_logs_room_created_idx on public.room_moderation_logs(room_id, created_at desc);

alter table public.rooms enable row level security;
alter table public.room_members enable row level security;
alter table public.room_messages enable row level security;
alter table public.room_moderation_logs enable row level security;
alter table public.room_gift_events enable row level security;
alter table public.room_secrets enable row level security;

-- Private helper functions are not exposed through the public API schema.
create schema if not exists private;

create or replace function private.is_room_member(p_room_id uuid)
returns boolean
language sql stable security definer
set search_path = ''
as $$
  select exists (
    select 1 from public.room_members m
    where m.room_id = p_room_id and m.user_id = (select auth.uid())
  );
$$;

create or replace function private.is_room_moderator(p_room_id uuid)
returns boolean
language sql stable security definer
set search_path = ''
as $$
  select exists (
    select 1 from public.room_members m
    where m.room_id = p_room_id
      and m.user_id = (select auth.uid())
      and m.role in ('owner','moderator')
  );
$$;

create or replace function private.is_room_owner(p_room_id uuid)
returns boolean
language sql stable security definer
set search_path = ''
as $$
  select exists (
    select 1 from public.rooms r
    where r.id = p_room_id and r.owner_id = (select auth.uid())
  );
$$;

revoke all on function private.is_room_member(uuid) from public;
revoke all on function private.is_room_moderator(uuid) from public;
revoke all on function private.is_room_owner(uuid) from public;
grant usage on schema private to authenticated;
grant execute on function private.is_room_member(uuid) to authenticated;
grant execute on function private.is_room_moderator(uuid) to authenticated;
grant execute on function private.is_room_owner(uuid) to authenticated;

-- Make this setup safe to re-run if an earlier attempt stopped part-way through.
drop policy if exists "Discover public rooms or own rooms" on public.rooms;
drop policy if exists "Owners update their room" on public.rooms;
drop policy if exists "Members can read room membership" on public.room_members;
drop policy if exists "Members can read room messages" on public.room_messages;
drop policy if exists "Members can send messages as themselves" on public.room_messages;
drop policy if exists "Moderators can read moderation logs" on public.room_moderation_logs;
drop policy if exists "Members can read room gift events" on public.room_gift_events;
drop policy if exists "Room members can receive private room realtime" on realtime.messages;
drop policy if exists "Room members can send private room realtime" on realtime.messages;

-- Public rooms can be discovered; private rooms are visible only to their members.
create policy "Discover public rooms or own rooms"
on public.rooms for select to anon, authenticated
using (is_public = true or owner_id = (select auth.uid()) or private.is_room_member(id));

create policy "Owners update their room"
on public.rooms for update to authenticated
using (owner_id = (select auth.uid()))
with check (owner_id = (select auth.uid()));

create policy "Members can read room membership"
on public.room_members for select to authenticated
using (private.is_room_member(room_id));

create policy "Members can read room messages"
on public.room_messages for select to authenticated
using (private.is_room_member(room_id));

create policy "Members can send messages as themselves"
on public.room_messages for insert to authenticated
with check (
  sender_id = (select auth.uid())
  and private.is_room_member(room_id)
  and exists (
    select 1 from public.rooms r
    where r.id = room_id
      and coalesce(r.settings->>'chat_mode','all') <> 'disabled'
  )
);

create policy "Moderators can read moderation logs"
on public.room_moderation_logs for select to authenticated
using (private.is_room_moderator(room_id));

create policy "Members can read room gift events"
on public.room_gift_events for select to authenticated
using (private.is_room_member(room_id));

-- Secret hashes are intentionally inaccessible to client roles.
revoke all on public.room_secrets from anon, authenticated;
revoke all on public.rooms, public.room_members, public.room_messages,
  public.room_moderation_logs, public.room_gift_events from anon, authenticated;
grant select on public.rooms to anon, authenticated;
grant update (name, description, is_public, cover_path, settings, updated_at)
  on public.rooms to authenticated;
grant select on public.room_members, public.room_messages, public.room_moderation_logs,
  public.room_gift_events to authenticated;
grant insert (room_id, sender_id, body) on public.room_messages to authenticated;

-- Creating a room and owner membership is one transaction.
create or replace function public.create_room(
  p_name text,
  p_description text default '',
  p_is_public boolean default true
)
returns uuid
language plpgsql security definer
set search_path = ''
as $$
declare
  v_room_id uuid;
  v_user_id uuid := (select auth.uid());
begin
  if v_user_id is null then raise exception 'Authentication required'; end if;
  insert into public.rooms(owner_id, name, description, is_public)
  values (v_user_id, trim(p_name), coalesce(p_description,''), coalesce(p_is_public,true))
  returning id into v_room_id;
  insert into public.room_members(room_id, user_id, role)
  values (v_room_id, v_user_id, 'owner');
  return v_room_id;
end;
$$;

-- Joining is server-checked; a locked room requires the correct password.
create or replace function public.join_room(p_room_id uuid, p_password text default null)
returns void
language plpgsql security definer
set search_path = ''
as $$
declare
  v_user_id uuid := (select auth.uid());
  v_locked boolean;
  v_hash text;
begin
  if v_user_id is null then raise exception 'Authentication required'; end if;
  select r.is_locked into v_locked from public.rooms r where r.id = p_room_id and r.is_public = true;
  if not found then raise exception 'Room not found or unavailable'; end if;
  if v_locked then
    select s.password_hash into v_hash from public.room_secrets s where s.room_id = p_room_id;
    if v_hash is null or p_password is null or extensions.crypt(p_password, v_hash) <> v_hash then
      raise exception 'Incorrect room password';
    end if;
  end if;
  insert into public.room_members(room_id, user_id)
  values (p_room_id, v_user_id)
  on conflict (room_id, user_id) do update set last_seen_at = now();
end;
$$;

create or replace function public.set_room_password(p_room_id uuid, p_password text default null)
returns void
language plpgsql security definer
set search_path = ''
as $$

declare
  v_user_id uuid := (select auth.uid());
begin
  if v_user_id is null then raise exception 'Authentication required'; end if;
  if not exists (select 1 from public.rooms r where r.id = p_room_id and r.owner_id = v_user_id) then
    raise exception 'Only the room owner can change the room password';
  end if;
  if p_password is null or length(p_password) = 0 then
    delete from public.room_secrets where room_id = p_room_id;
    update public.rooms set is_locked = false, updated_at = now() where id = p_room_id;
  else
    if length(p_password) < 4 or length(p_password) > 64 then raise exception 'Password length must be 4 to 64 characters'; end if;
    insert into public.room_secrets(room_id, password_hash, updated_at)
    values (p_room_id, extensions.crypt(p_password, extensions.gen_salt('bf')), now())
    on conflict (room_id) do update set password_hash = excluded.password_hash, updated_at = now();
    update public.rooms set is_locked = true, updated_at = now() where id = p_room_id;
  end if;
end;
$$;

revoke all on function public.set_room_password(uuid,text) from public;
grant execute on function public.set_room_password(uuid,text) to authenticated;

create or replace function public.leave_room(p_room_id uuid)
returns void
language plpgsql security definer
set search_path = ''
as $$
begin
  delete from public.room_members
  where room_id = p_room_id and user_id = (select auth.uid()) and role <> 'owner';
end;
$$;

revoke all on function public.create_room(text,text,boolean) from public;
revoke all on function public.join_room(uuid,text) from public;
revoke all on function public.leave_room(uuid) from public;
grant execute on function public.create_room(text,text,boolean) to authenticated;
grant execute on function public.join_room(uuid,text) to authenticated;
grant execute on function public.leave_room(uuid) to authenticated;

-- Only authenticated members can subscribe to private room channels.
create policy "Room members can receive private room realtime"
on realtime.messages for select to authenticated
using (
  exists (
    select 1 from public.room_members m
    where m.room_id::text = split_part(realtime.topic(), ':', 2)
      and m.user_id = (select auth.uid())
  )
);

create policy "Room members can send private room realtime"
on realtime.messages for insert to authenticated
with check (
  exists (
    select 1 from public.room_members m
    where m.room_id::text = split_part(realtime.topic(), ':', 2)
      and m.user_id = (select auth.uid())
  )
);

-- Realtime publication for durable room state changes.
do $$
begin
  alter publication supabase_realtime add table public.room_members;
exception when duplicate_object then null;
end $$;
do $$
begin
  alter publication supabase_realtime add table public.room_messages;
exception when duplicate_object then null;
end $$;
