/* HALA MANOPLY Room API adapter.
   Configure window.HALA_ROOM_API_BASE with the deployed HTTPS API URL before enabling online rooms.
   This module deliberately fails closed when no server is configured; it never pretends local actions are online. */
(function(){
'use strict';
const BASE=String(window.HALA_ROOM_API_BASE||'').replace(/\/$/,'');
const TOKEN_KEY='hmAuthToken';
async function request(path,options={}){
 if(!BASE)throw new Error('خادم الغرف غير مربوط بعد. يلزم إعداد رابط API.');
 const headers=Object.assign({'Content-Type':'application/json'},options.headers||{});
 const token=localStorage.getItem(TOKEN_KEY);if(token)headers.Authorization='Bearer '+token;
 const response=await fetch(BASE+path,Object.assign({},options,{headers}));
 let body={};try{body=await response.json()}catch(e){}
 if(!response.ok)throw new Error(body.message||('HTTP '+response.status));
 return body;
}
const json=(method,data)=>({method,body:JSON.stringify(data||{})});
window.HalaRoomAPI={
 isConfigured:()=>!!BASE,
 createRoom:data=>request('/v1/rooms',json('POST',data)),
 getRoom:id=>request('/v1/rooms/'+encodeURIComponent(id)),
 listRooms:params=>request('/v1/rooms'+(params?'?'+new URLSearchParams(params):'')),
 joinRoom:(id,data)=>request('/v1/rooms/'+encodeURIComponent(id)+'/join',json('POST',data)),
 leaveRoom:id=>request('/v1/rooms/'+encodeURIComponent(id)+'/leave',json('POST')),
 updateRoom:(id,data)=>request('/v1/rooms/'+encodeURIComponent(id),json('PATCH',data)),
 updateMember:(id,userId,data)=>request('/v1/rooms/'+encodeURIComponent(id)+'/members/'+encodeURIComponent(userId),json('PATCH',data)),
 sendMessage:(id,data)=>request('/v1/rooms/'+encodeURIComponent(id)+'/messages',json('POST',data)),
 sendGift:(id,data)=>request('/v1/rooms/'+encodeURIComponent(id)+'/gifts',json('POST',data)),
 getLogs:(id,params)=>request('/v1/rooms/'+encodeURIComponent(id)+'/logs'+(params?'?'+new URLSearchParams(params):'')),
 setMicPermission:(id,data)=>request('/v1/rooms/'+encodeURIComponent(id)+'/mic-permissions',json('PUT',data)),
 health:()=>request('/health')
};
window.HalaRoomAPIErrorMessage=e=>e&&e.message?e.message:'تعذر الاتصال بخادم الغرف';
})();
