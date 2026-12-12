/* HALA MANOPLY room backend — Supabase JS v2. Client contains publishable key only. */
(function(){
'use strict';
const URL='https://etwqrbbkhppnczlrqazh.supabase.co';
const KEY='sb_publishable_04vnIaOLHTJfM7VFWZ7etQ_kxgBhDDb';
const sdk=window.supabase;
if(!sdk||!sdk.createClient){window.HalaRoomAPI={isConfigured:()=>false};window.HalaRoomAPIErrorMessage=()=> 'تعذر تحميل مكتبة الاتصال. تحقق من الإنترنت.';return;}
const client=sdk.createClient(URL,KEY,{auth:{persistSession:true,autoRefreshToken:true,detectSessionInUrl:true}});
window.halaSupabase=client;
function fail(error){if(error)throw new Error(error.message||'تعذر تنفيذ العملية');}
async function data(q){const r=await q;fail(r.error);return r.data;}
window.HalaRoomAPI={
isConfigured:()=>true, projectUrl:URL,
getSession:async()=>{const r=await client.auth.getSession();fail(r.error);return r.data.session;},
getUser:async()=>{const r=await client.auth.getUser();fail(r.error);return r.data.user;},
getCurrentUser:async()=>{const r=await client.auth.getUser();fail(r.error);return r.data.user;},
listMembers:async(id)=>data(client.rpc('get_room_members',{p_room_id:id})),
setMicSeat:async(id,seat)=>data(client.rpc('set_room_mic_seat',{p_room_id:id,p_seat:seat})),
setMicState:async(id,state)=>data(client.rpc('set_room_mic_state',{p_room_id:id,p_state:state})),
signIn:async(email,password)=>{const r=await client.auth.signInWithPassword({email,password});fail(r.error);return r.data;},
signUp:async(email,password,name)=>{const r=await client.auth.signUp({email,password,options:{data:{display_name:name}}});fail(r.error);return r.data;},
signInGuest:async()=>{const r=await client.auth.signInAnonymously();fail(r.error);return r.data;},
resetPassword:async(email)=>{const r=await client.auth.resetPasswordForEmail(email);fail(r.error);return r.data;},
signOut:async()=>{const r=await client.auth.signOut();fail(r.error);return true;},
createRoom:async(v)=>data(client.rpc('create_room',{p_name:v.name,p_description:v.description||'',p_is_public:v.is_public!==false})),
getRoom:async(id)=>data(client.from('rooms').select('*').eq('id',id).single()),
listRooms:async(params={})=>{let q=client.from('rooms').select('id,owner_id,name,description,is_public,is_locked,mic_capacity,room_level,room_xp,created_at').eq('is_public',true).order('created_at',{ascending:false}).limit(Math.min(Number(params.limit)||30,100));if(params.query)q=q.ilike('name','%'+String(params.query).replace(/[%,]/g,'')+'%');return data(q);},
joinRoom:async(id,v={})=>data(client.rpc('join_room',{p_room_id:id,p_password:v.password||null})),
leaveRoom:async(id)=>data(client.rpc('leave_room',{p_room_id:id})),
updateRoom:async(id,v)=>data(client.from('rooms').update(v).eq('id',id).select().single()),
updateMember:async()=>{throw new Error('إدارة العضويات تحتاج إجراء خادم بصلاحيات موثقة؛ لم نفعّلها بشكل غير آمن.');},
sendMessage:async(id,v)=>data(client.from('room_messages').insert({room_id:id,sender_id:v.sender_id,body:v.body}).select().single()),
sendGift:async()=>{throw new Error('إرسال الهدايا والمحفظة يحتاجان تحققاً خادمياً قبل تفعيلهما.');},
getLogs:async(id)=>data(client.from('room_moderation_logs').select('*').eq('room_id',id).order('created_at',{ascending:false}).limit(100)),
setRoomPassword:async(id,password)=>data(client.rpc('set_room_password',{p_room_id:id,p_password:password||null})),
setMicPermission:async()=>{throw new Error('إدارة صلاحيات المايك ستُفعّل عبر إجراء خادم محمي.');},
subscribeRoom:(id,handlers={})=>{const ch=client.channel('room:'+id,{config:{private:true,presence:{key:'room-'+id},broadcast:{ack:true}}}).on('postgres_changes',{event:'*',schema:'public',table:'room_members',filter:'room_id=eq.'+id},p=>handlers.members&&handlers.members(p)).on('postgres_changes',{event:'INSERT',schema:'public',table:'room_messages',filter:'room_id=eq.'+id},p=>handlers.message&&handlers.message(p.new)).on('broadcast',{event:'room_event'},p=>handlers.event&&handlers.event(p.payload)).subscribe();return ch;},
unsubscribeRoom:async(ch)=>{if(ch)await client.removeChannel(ch);},
health:async()=>{const r=await client.from('rooms').select('id').limit(1);fail(r.error);return {ok:true};}
};
window.HalaRoomAPIErrorMessage=e=>e&&e.message?e.message:'تعذر الاتصال بخادم الغرف';
})();