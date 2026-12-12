-- HALA MANOPLY: live microphone seats and member profiles
alter table public.room_members
  add column if not exists mic_seat smallint;

alter table public.room_members
  drop constraint if exists room_members_mic_seat_check;
alter table public.room_members
  add constraint room_members_mic_seat_check
  check (mic_seat is null or mic_seat between 1 and 30);

create unique index if not exists room_members_unique_mic_seat
  on public.room_members(room_id, mic_seat)
  where mic_seat is not null;

create or replace function public.set_room_mic_seat(p_room_id uuid, p_seat smallint)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_user_id uuid := (select auth.uid());
  v_capacity smallint;
begin
  if v_user_id is null then raise exception 'Authentication required'; end if;
  if p_seat is not null and (p_seat < 1 or p_seat > 30) then
    raise exception 'Invalid microphone seat';
  end if;
  select r.mic_capacity into v_capacity
  from public.rooms r
  where r.id = p_room_id
    and (r.is_public = true or r.owner_id = v_user_id or private.is_room_member(r.id));
  if not found then raise exception 'Room not found or unavailable'; end if;
  if p_seat is not null and p_seat > v_capacity then
    raise exception 'This microphone seat is unavailable';
  end if;
  if not exists (
    select 1 from public.room_members m
    where m.room_id = p_room_id and m.user_id = v_user_id
  ) then raise exception 'Join the room before taking a microphone'; end if;
  if p_seat is not null and exists (
    select 1 from public.room_members m
    where m.room_id = p_room_id and m.mic_seat = p_seat and m.user_id <> v_user_id
  ) then raise exception 'This microphone is already occupied'; end if;
  update public.room_members
  set mic_seat = p_seat,
      mic_state = case when p_seat is null then 'off' else 'on' end,
      last_seen_at = now()
  where room_id = p_room_id and user_id = v_user_id;
end;
$$;

create or replace function public.set_room_mic_state(p_room_id uuid, p_state text)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_user_id uuid := (select auth.uid());
begin
  if v_user_id is null then raise exception 'Authentication required'; end if;
  if p_state not in ('on','muted','off') then raise exception 'Invalid microphone state'; end if;
  update public.room_members
  set mic_state = p_state,
      mic_seat = case when p_state = 'off' then null else mic_seat end,
      last_seen_at = now()
  where room_id = p_room_id and user_id = v_user_id;
  if not found then raise exception 'Room membership not found'; end if;
end;
$$;

create or replace function public.get_room_members(p_room_id uuid)
returns table (
  user_id uuid,
  display_name text,
  avatar_url text,
  role text,
  mic_state text,
  mic_seat smallint,
  joined_at timestamptz
)
language plpgsql
stable
security definer
set search_path = ''
as $$
begin
  if not private.is_room_member(p_room_id) then
    raise exception 'Room membership required';
  end if;
  return query
  select m.user_id,
         coalesce(nullif(u.raw_user_meta_data->>'display_name',''),
                  nullif(u.raw_user_meta_data->>'name',''),
                  'عضو') as display_name,
         nullif(u.raw_user_meta_data->>'avatar_url','') as avatar_url,
         m.role, m.mic_state, m.mic_seat, m.joined_at
  from public.room_members m
  join auth.users u on u.id = m.user_id
  where m.room_id = p_room_id
  order by m.joined_at asc;
end;
$$;

revoke all on function public.set_room_mic_seat(uuid,smallint) from public;
revoke all on function public.set_room_mic_state(uuid,text) from public;
revoke all on function public.get_room_members(uuid) from public;
grant execute on function public.set_room_mic_seat(uuid,smallint) to authenticated;
grant execute on function public.set_room_mic_state(uuid,text) to authenticated;
grant execute on function public.get_room_members(uuid) to authenticated;
