(function(){
const K='hmRoomFeatureState',D={layout:5,background:'default',locked:false,password:'',eyeComfort:false,noiseReduction:false,notice:'',welcome:'أهلاً وسهلاً بكم',welcomeEnabled:true};
function S(){try{return Object.assign({},D,JSON.parse(localStorage.getItem(K)||'{}'))}catch(e){return Object.assign({},D)}}
function save(p){localStorage.setItem(K,JSON.stringify(Object.assign(S(),p)))}
function esc(v){return String(v||'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}
function style(){if(document.getElementById('hmrf-style'))return;let s=document.createElement('style');s.id='hmrf-style';s.textContent='#hmrf{position:fixed;inset:0;z-index:90;pointer-events:none;font-family:Tahoma,Arial}#hmrf .bg{position:absolute;inset:0;background:#000b;display:flex;align-items:flex-end;justify-content:center;opacity:0;pointer-events:none;transition:.2s}#hmrf .bg.on{opacity:1;pointer-events:auto}#hmrf .sheet{width:min(520px,100%);max-height:88dvh;overflow:auto;border:1px solid #b58a48;border-bottom:0;border-radius:25px 25px 0 0;padding:17px 16px calc(22px + env(safe-area-inset-bottom));background:linear-gradient(150deg,#211a10,#080808 72%);color:#f4e2bd;transform:translateY(20px);transition:.2s}#hmrf .bg.on .sheet{transform:none}#hmrf h3{margin:0;color:#f5d18e;font-size:17px}#hmrf .head{display:flex;justify-content:space-between;align-items:center;margin-bottom:14px}#hmrf button{font:inherit;cursor:pointer}#hmrf .x{width:34px;height:34px;border:1px solid #76582f;border-radius:50%;background:#15110c;color:#f1d49a;font-size:21px}#hmrf .grid{display:grid;grid-template-columns:repeat(3,1fr);gap:9px}#hmrf .tile{min-height:82px;border:1px solid #72552e;border-radius:15px;background:linear-gradient(145deg,#2a2115,#0b0a09);color:#f2d7a3;padding:9px 4px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:7px;font-size:11px}#hmrf .tile i{font-style:normal;font-size:24px}#hmrf .row{display:flex;align-items:center;justify-content:space-between;gap:10px;padding:12px 3px;border-bottom:1px solid #47351e;font-size:13px}#hmrf .muted{font-size:11px;color:#a99c80;line-height:1.7}#hmrf .opts,#hmrf .cards{display:grid;grid-template-columns:repeat(2,1fr);gap:8px}#hmrf .opt,#hmrf .card{padding:13px 9px;border:1px solid #604827;border-radius:13px;background:#15110c;color:#e9d4a8;text-align:center;font-size:12px}#hmrf .opt.active{border-color:#f1c36d;background:#2b2113}#hmrf label{display:block;color:#d6c29b;font-size:12px;margin-top:10px}#hmrf input:not([type=checkbox]),#hmrf select,#hmrf textarea{width:100%;border:1px solid #72552e;border-radius:12px;background:#090909;color:white;padding:11px;font:inherit;margin:5px 0 10px}#hmrf textarea{min-height:65px}#hmrf .btn{border:1px solid #b58a48;border-radius:12px;background:linear-gradient(#ffe2a0,#bd7d28);color:#17100a;font-weight:bold;padding:10px 13px;margin-top:10px}#hmrf .secondary{background:#211a10;color:#e9d3a8}#hmrf .card{padding:14px}#hmrf .card b{display:block;margin:7px 0}';
document.head.appendChild(s)}
function open(t,h){style();let r=document.getElementById('hmrf');if(!r){r=document.createElement('div');r.id='hmrf';document.body.appendChild(r)}r.innerHTML='<div class="bg on" id="hmrf-bg"><section class="sheet"><div class="head"><h3>'+t+'</h3><button class="x" onclick="hmrfClose()">×</button></div>'+h+'</section></div>';r.querySelector('#hmrf-bg').onclick=e=>{if(e.target.id==='hmrf-bg')close()}}
function close(){let r=document.getElementById('hmrf');if(r)r.innerHTML=''}window.hmrfClose=close;
function menu(){open('مميزات الغرفة','<div class="grid">'+[['🎙','أنماط المايكات','layouts'],['🖼','خلفيات الغرفة','backgrounds'],['🔐','قفل الغرفة','lock'],['🎁','الهدايا','gifts'],['⭐','نجم الحظ','luck'],['📋','السجل والمعلومات','records'],['⚙','إدارة الغرفة','owner'],['🔊','الصوت والراحة','sound'],['🎖','المكافآت اليومية','daily'],['♫','مشغل الموسيقى','music'],['👥','الأعضاء والعقوبات','members'],['✉','دعوة الأصدقاء','invite']].map(x=>'<button class="tile" onclick="hmrfFeature(\''+x[2]+'\')"><i>'+x[0]+'</i>'+x[1]+'</button>').join('')+'</div><p class="muted">التصاميم والأسعار نضيفها ونحددها لاحقاً بهوية HALA MANOPLY.</p>')}
function feature(k){let s=S(),h='';
if(k==='layouts')h='<p class="muted">اختر تخطيط المايكات. الأنماط الإضافية قابلة للفتح لاحقاً.</p><div class="opts">'+[5,7,9,10,11,15].map(v=>'<button class="opt '+(s.layout===v?'active':'')+'" onclick="hmrfLayout('+v+')">'+v+' مايك'+(v>9?' 🔒':'')+'</button>').join('')+'</div><p class="muted">سعر الفتح يحدد لاحقاً.</p>';
if(k==='backgrounds')h='<div class="opts"><button class="opt" onclick="hmrfBg(\'default\')">الأساسي</button><button class="opt" onclick="hmrfBg(\'royal\')">رويال 🔒</button><button class="opt" onclick="hmrfBg(\'animal\')">الحيوان 🔒</button></div><label>رفع خلفية من الجهاز</label><input id="hmrf-file" type="file" accept="image/*" onchange="hmrfUpload(this)"><p class="muted">نضيف الصور النهائية لاحقاً.</p>';
if(k==='lock')h='<div class="row"><span>حالة القفل</span><b>'+(s.locked?'مقفلة':'مفتوحة')+'</b></div><label>كلمة مرور الغرفة</label><input id="hmrf-pass" type="password" placeholder="كلمة المرور"><button class="btn" onclick="hmrfLock()">تفعيل القفل</button> <button class="btn secondary" onclick="hmrfUnlock()">إلغاء القفل</button><p class="muted">تفعيل الدخول الآمن فعلياً يحتاج خادماً.</p>';
if(k==='gifts')h='<div class="opts">'+[['🌹','وردة'],['🎁','هدية'],['👑','تاج'],['💎','جوهرة'],['🚗','سيارة'],['🏰','قصر']].map(x=>'<div class="card">'+x[0]+'<b>'+x[1]+'</b><small>السعر يحدد لاحقاً</small></div>').join('')+'</div><p class="muted">التبويبات: كلاسيكي، النشاط، هدايا على الدرب، نادي الأعضاء.</p>';
if(k==='luck')h='<div class="opts"><div class="card">⭐<b>السحب العادي</b><small>السعر يحدد لاحقاً</small></div><div class="card">🌟<b>السحب الفاخر</b><small>السعر يحدد لاحقاً</small></div></div><p class="muted">الترتيب والسحب والمكافآت تُربط لاحقاً.</p>';
if(k==='records')h='<div class="row">مستوى الغرفة <b>0</b></div><div class="row">نقاط الخبرة <b>0 / 10,000</b></div><div class="row">سجل الهدايا والتكريم <button class="btn secondary" onclick="hmrfInfo(\'سجل الهدايا والتكريم\')">فتح</button></div><div class="row">سجل الرسائل والتنبيهات <button class="btn secondary" onclick="hmrfInfo(\'سجل الرسائل والتنبيهات\')">فتح</button></div><div class="row">اللحظات <button class="btn secondary" onclick="hmrfInfo(\'اللحظات\')">فتح</button></div>';
if(k==='owner')h='<label>إذن المايك</label><select id="hmrf-mic"><option value="all">الجميع</option><option value="owner">المالك والمشرفون</option><option value="request">بطلب إذن</option></select><label>قيود المراسلة</label><select id="hmrf-chat"><option>الجميع</option><option>الأعضاء فقط</option><option>إيقاف الرسائل</option></select><label>حظر الكلمات المفتاحية</label><input id="hmrf-words" value="'+esc(s.words)+'" placeholder="افصل الكلمات بفاصلة"><label>إشعار الغرفة</label><textarea id="hmrf-notice">'+esc(s.notice)+'</textarea><label>رسالة الترحيب</label><textarea id="hmrf-welcome">'+esc(s.welcome)+'</textarea><div class="row">تفعيل الترحيب <input id="hmrf-won" type="checkbox" '+(s.welcomeEnabled?'checked':'')+'></div><button class="btn" onclick="hmrfOwnerSave()">حفظ الإعدادات</button>';
if(k==='sound')h='<div class="row">راحة العين <input type="checkbox" '+(s.eyeComfort?'checked':'')+' onchange="hmrfSave({eyeComfort:this.checked})"></div><div class="row">تقليل الضوضاء <input type="checkbox" '+(s.noiseReduction?'checked':'')+' onchange="hmrfSave({noiseReduction:this.checked})"></div><p class="muted">معالجة الضوضاء تحتاج ربط خدمة الصوت الحية.</p>';
if(k==='daily')h='<div class="card">🎖<b>المكافأة اليومية</b><small>'+(s.claimed?'تم استلامها اليوم':'متاحة للاستلام')+'</small><button class="btn" onclick="hmrfDaily()" '+(s.claimed?'disabled':'')+'>استلام</button></div><p class="muted">قيمة المكافأة تحدد لاحقاً.</p>';
if(k==='music')h='<label>اختيار ملف صوتي</label><input id="hmrf-audio" type="file" accept="audio/*" onchange="hmrfPlay(this)"><audio id="hmrf-player" controls style="width:100%"></audio><div class="row">تكرار <input type="checkbox" onchange="document.getElementById(\'hmrf-player\').loop=this.checked"></div><p class="muted">الصوت حالياً محلي على الجهاز، ومشاركته تحتاج خادم صوت.</p>';
if(k==='members')h='<div class="row">إضافة / إزالة مشرف <button class="btn secondary" onclick="hmrfInfo(\'إدارة المشرفين والصلاحيات\')">فتح</button></div><div class="row">إزالة الأعضاء <button class="btn secondary" onclick="hmrfInfo(\'إزالة الأعضاء\')">فتح</button></div><div class="row">قائمة حظر دخول الغرفة <button class="btn secondary" onclick="hmrfInfo(\'قائمة الحظر\')">فتح</button></div><div class="row">سجلات العقوبات <button class="btn secondary" onclick="hmrfInfo(\'سجلات العقوبات\')">فتح</button></div><div class="row">رسوم العضوية <b>تحدد لاحقاً</b></div><div class="row">إزالة غير النشطين تلقائياً <button class="btn secondary" onclick="hmrfInfo(\'إعداد إزالة غير النشطين\')">إعداد</button></div>';
if(k==='invite')h='<p class="muted">مشاركة رابط الغرفة أو استدعاء الأعضاء.</p><button class="btn" onclick="hmrfInvite()">نسخ رابط الدعوة</button>';
open(({layouts:'أنماط المايكات',backgrounds:'خلفيات الغرفة',lock:'قفل الغرفة',gifts:'الهدايا',luck:'نجم الحظ',records:'معلومات وسجل الغرفة',owner:'إدارة الغرفة',sound:'الصوت والراحة',daily:'المكافآت اليومية',music:'مشغل الموسيقى',members:'الأعضاء والعقوبات',invite:'دعوة الأصدقاء'})[k]||'الغرفة',h)}
window.hmrfFeature=feature;window.hmrfSave=save;
window.hmrfLayout=v=>{save({layout:v});close();alert('تم اختيار تخطيط '+v+' مايك في النموذج')};
window.hmrfBg=v=>{save({background:v});const c=document.querySelector('.room-full-card,.room-panel');if(c)c.style.background=v==='royal'?'radial-gradient(ellipse at 50% 20%,#55401d,#09090c 70%)':v==='animal'?'radial-gradient(ellipse at 50% 20%,#3c3021,#09090c 70%)':'';close()};
window.hmrfUpload=input=>{let f=input.files&&input.files[0];if(!f)return;let r=new FileReader();r.onload=()=>{try{localStorage.setItem('hmRoomBgImage',r.result);save({background:'custom'});let c=document.querySelector('.room-full-card,.room-panel');if(c)c.style.backgroundImage='linear-gradient(#0005,#0008),url("'+r.result+'")';close()}catch(e){alert('الصورة كبيرة على مساحة التخزين')}};r.readAsDataURL(f)};
window.hmrfLock=()=>{let p=document.getElementById('hmrf-pass').value.trim();if(!p)return alert('اكتب كلمة المرور');save({locked:true,password:p});close();alert('تم حفظ إعداد القفل في النموذج')};window.hmrfUnlock=()=>{save({locked:false,password:''});close()};
window.hmrfInfo=t=>alert(t+' — واجهة النظام قيد الإكمال');
window.hmrfOwnerSave=()=>{save({micPermission:document.getElementById('hmrf-mic').value,chatPermission:document.getElementById('hmrf-chat').value,words:document.getElementById('hmrf-words').value,notice:document.getElementById('hmrf-notice').value,welcome:document.getElementById('hmrf-welcome').value,welcomeEnabled:document.getElementById('hmrf-won').checked});close();alert('تم حفظ الإعدادات محلياً')};
window.hmrfDaily=()=>{save({claimed:true});close();alert('تم تسجيل استلام المكافأة التجريبية')};
window.hmrfPlay=input=>{let f=input.files&&input.files[0],p=document.getElementById('hmrf-player');if(f){p.src=URL.createObjectURL(f);p.play().catch(()=>{})}};
window.hmrfInvite=()=>{let u=location.href.split('#')[0]+'#room='+encodeURIComponent(document.getElementById('activeRoomName')?.textContent||'room');if(navigator.clipboard?.writeText)navigator.clipboard.writeText(u).then(()=>alert('تم نسخ رابط الدعوة')).catch(()=>alert(u));else alert(u)};
document.addEventListener('DOMContentLoaded',()=>{let m=document.getElementById('powerMenu');if(m&&!m.querySelector('[data-hmrf]')){let b=document.createElement('button');b.dataset.hmrf='1';b.textContent='✦　مميزات الغرفة';b.onclick=menu;m.appendChild(b)}try{let bg=localStorage.getItem('hmRoomBgImage');let c=document.querySelector('.room-full-card,.room-panel');if(bg&&c&&S().background==='custom')c.style.backgroundImage='linear-gradient(#0005,#0008),url("'+bg+'")'}catch(e){}});
window.openRoomFeatureMenu=menu;
})();

(function(){
const KEY='hmRoomFeatureState';
function read(){try{return JSON.parse(localStorage.getItem(KEY)||'{}')}catch(e){return {}}}
function write(p){localStorage.setItem(KEY,JSON.stringify(Object.assign(read(),p)))}
function toast(t){let n=document.getElementById('hmrf-toast');if(!n){n=document.createElement('div');n.id='hmrf-toast';n.style.cssText='position:fixed;z-index:120;bottom:95px;left:50%;transform:translateX(-50%);background:#211a10;border:1px solid #b58a48;border-radius:13px;padding:10px 15px;color:#f4d69c;font:12px Tahoma;max-width:90%;text-align:center';document.body.appendChild(n)}n.textContent=t;n.hidden=false;clearTimeout(window.hmrfToastTimer);window.hmrfToastTimer=setTimeout(()=>n.hidden=true,2200)}
window.hmrfLayout=function(count){
const row=document.querySelector('.room-player-row');if(!row)return;
const current=window.currentRoomSeat||1;
const mic='<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="9" y="3" width="6" height="11" rx="3"/><path d="M5.5 11a6.5 6.5 0 0 0 13 0M12 17.5V21m-4 0h8"/></svg>';
row.innerHTML='';
for(let i=count;i>=1;i--){const b=document.createElement('button');b.className='room-player'+(i===current?' owner current-seat':'');b.dataset.roomSeat=String(i);b.onclick=()=>{if(typeof window.selectRoomSeat==='function')window.selectRoomSeat(i)};b.innerHTML='<span class="room-player-avatar">'+(i===current?'♙':mic)+'</span><b>'+(i===current?'Guest_5...':i)+'</b>';row.appendChild(b)}
write({layout:count});toast('تم تطبيق تخطيط '+count+' مايك');
};
window.hmrfMemberAction=function(action){
const label=action==='moderators'?'إدارة المشرفين':action==='banned'?'قائمة الحظر':'الأعضاء المكتومون';
let arr=read()[action]||[];
let value=prompt(label+'\n'+(arr.length?arr.join('\n'):'لا توجد أسماء')+'\n\nأدخل اسم أو ID لإضافته. اتركه فارغاً للإلغاء.');
if(!value||!value.trim())return;
arr.push(value.trim());write({[action]:arr});toast('تمت إضافة '+value.trim()+' إلى القائمة المحلية');
};
window.hmrfRemoveMember=function(action){
let arr=read()[action]||[];if(!arr.length)return toast('القائمة فارغة');
let value=prompt('اكتب الاسم أو ID المراد إزالته:\n'+arr.join('\n'));
if(!value)return;arr=arr.filter(x=>x!==value.trim());write({[action]:arr});toast('تم تحديث القائمة');
};
window.hmrfOpenMemberTools=function(){
const html='<div class="row"><span>المشرفون</span><button class="btn secondary" onclick="hmrfMemberAction(\'moderators\')">إدارة</button></div><div class="row"><span>الأعضاء المكتومون</span><button class="btn secondary" onclick="hmrfMemberAction(\'muted\')">إدارة</button></div><div class="row"><span>قائمة الحظر</span><button class="btn secondary" onclick="hmrfMemberAction(\'banned\')">إدارة</button></div><p class="muted">القوائم محفوظة محلياً في النموذج. تنفيذ العقوبات على حسابات الأعضاء يتطلب خادماً.</p>';
window.hmrfOpen('الأعضاء والعقوبات',html);
};
const oldFeature=window.hmrfFeature;
window.hmrfFeature=function(k){
if(k==='members'){window.hmrfOpenMemberTools();return}
if(oldFeature)oldFeature(k);
};
const oldEnter=window.enterRoom;
if(typeof oldEnter==='function')window.enterRoom=function(name){
const s=read();
if(s.locked){const p=prompt('الغرفة مقفلة. أدخل كلمة المرور');if(p===null||p!==s.password){toast('كلمة المرور غير صحيحة');return}}
oldEnter(name);
if(s.welcomeEnabled!==false&&s.welcome)setTimeout(()=>toast(s.welcome),350);
};
document.addEventListener('DOMContentLoaded',()=>{const s=read();if(s.layout&&s.layout!==5)setTimeout(()=>window.hmrfLayout(s.layout),100)});
})();
