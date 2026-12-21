const KEY='campussphere-demo-v1';
const seed={
  role:'student',name:'Zihad',studentId:'EEE-21-1042',department:'Electrical & Electronic Engineering',semester:'3rd Year · 1st Semester',
  courses:[
    {id:'c1',code:'ETE-3521',name:'Digital Signal Processing',teacher:'Dr. Farhana Islam',members:44,cr:'Nusrat Jahan',color:'blue'},
    {id:'c2',code:'ETE-3522',name:'Design of Electronic Systems',teacher:'Engr. Mahmud Hasan',members:42,cr:'Zihad',color:'green'},
    {id:'c3',code:'ETE-3523',name:'Microprocessor & Interfacing',teacher:'Dr. S. Rahman',members:39,cr:'Tanim Ahmed',color:'orange'},
    {id:'c4',code:'ETE-3503',name:'Digital Electronics',teacher:'Dr. A. Karim',members:41,cr:'Mim Akter',color:'purple'},
    {id:'c5',code:'ETE-3525',name:'Antenna & Propagation',teacher:'Dr. N. Kabir',members:38,cr:'Rafi Ahmed',color:'blue'}
  ],
  tasks:[
    {id:1,title:'Finish DSP assignment',course:'ETE-3521',due:'2026-12-11',priority:'High',done:false},
    {id:2,title:'Prepare for ETE-3522 test',course:'ETE-3522',due:'2026-12-14',priority:'High',done:false},
    {id:3,title:'Complete Microprocessor lab report',course:'ETE-3523',due:'2026-12-10',priority:'Medium',done:true},
    {id:4,title:'Read Antenna Chapter 3',course:'ETE-3525',due:'2026-12-16',priority:'Low',done:false}
  ],
  notes:[
    {id:1,title:'Linear Block Codes',course:'ETE-3522',body:'Generator matrix, parity-check matrix, syndrome testing and error detection.',updated:'Today'},
    {id:2,title:'DSP — Sampling Theorem',course:'ETE-3521',body:'Sampling frequency must be at least twice the highest signal frequency.',updated:'Yesterday'},
    {id:3,title:'8085 Instruction Set',course:'ETE-3523',body:'DCR, JNZ, MOV, MVI and conditional branching notes.',updated:'Dec 7'}
  ],
  announcements:[
    {id:1,course:'ETE-3522',type:'Class Test',title:'CT 1 – Linear Block Codes',topic:'Linear Block Codes',number:'CT 1',date:'2026-12-15',start:'10:00',end:'11:00',syllabus:'Chapters 6.4.3–6.4.9',details:'Please bring your calculator and student ID.',status:'Published',created:'2026-12-08'},
    {id:2,course:'ETE-3521',type:'Assignment',title:'Assignment 3 Submission',topic:'Digital Filters',number:'Assignment 3',date:'2026-12-12',start:'23:59',end:'23:59',syllabus:'',details:'Submit as a single PDF.',status:'Published',created:'2026-12-09'},
    {id:3,course:'ETE-3523',type:'Class',title:'Microprocessor Lab Session',topic:'8085 Assembly Programming',number:'Lab',date:'2026-12-11',start:'14:00',end:'16:00',syllabus:'',details:'Lab 2, Computer Lab.',status:'Published',created:'2026-12-09'},
    {id:4,course:'EEE Department',type:'General',title:'Department Seminar on 5G Communication',topic:'5G Communication',number:'',date:'2026-12-20',start:'15:00',end:'16:30',syllabus:'',details:'All students are welcome.',status:'Scheduled',created:'2026-12-09'}
  ],
  materials:[
    {id:1,title:'Linear Block Code — Lecture Notes',course:'ETE-3522',category:'Lecture Notes',format:'PDF',size:'2.4 MB',uploader:'Zihad',date:'Dec 9, 2026'},
    {id:2,title:'Microprocessor Lab Sheet 04',course:'ETE-3523',category:'Lab Materials',format:'PDF',size:'1.1 MB',uploader:'Tanim Ahmed',date:'Dec 8, 2026'},
    {id:3,title:'Digital Signal Processing CT Questions',course:'ETE-3521',category:'Previous Questions',format:'PDF',size:'850 KB',uploader:'Nusrat Jahan',date:'Dec 7, 2026'},
    {id:4,title:'Digital Electronics — Chapter Slides',course:'ETE-3503',category:'Lecture Slides',format:'PPTX',size:'3.2 MB',uploader:'Mim Akter',date:'Dec 5, 2026'}
  ],
  groups:[
    {id:1,name:'ETE-3521 Study Group',members:25,kind:'Course Group',role:'Member'},
    {id:2,name:'EEE 35th Batch (Official)',members:120,kind:'Batch Group',role:'Member'},
    {id:3,name:'Project Team — DSP',members:5,kind:'Project Group',role:'Owner'}
  ],
  savedMaterials:[],
  batchCommunity:{id:'eee-5th-2026',name:'EEE · 5th Semester',department:'Electrical & Electronic Engineering',semester:'5th Semester',members:64,joined:true,cr:'Zihad',acrs:['Nusrat Jahan','Tanim Ahmed'],memberNames:['Zihad','Nusrat Jahan','Tanim Ahmed','Mim Akter','Rafi Ahmed','Sadia Islam','Arif Hossain']},
  roleAssignments:{crCourses:['ETE-3521','ETE-3522','ETE-3523','ETE-3503','ETE-3525'],acrCourses:['ETE-3521','ETE-3522','ETE-3523','ETE-3503','ETE-3525']},
  notifications:[
    {id:1,title:'New class test announced',text:'CT 1 – Linear Block Codes · ETE-3522',date:'1 hour ago',read:false},
    {id:2,title:'Assignment deadline approaching',text:'Assignment 3 · ETE-3521',date:'Yesterday',read:false},
    {id:3,title:'New department material uploaded',text:'Digital Electronics — Chapter Slides',date:'Dec 9',read:false}
  ],files:[],events:[]
};
let data;
try{data=JSON.parse(localStorage.getItem(KEY))||structuredClone(seed)}catch(e){data=structuredClone(seed)}
// Lightweight migration keeps earlier preview data compatible with this build.
data.savedMaterials ||= [];
data.batchCommunity ||= structuredClone(seed.batchCommunity);
data.roleAssignments ||= structuredClone(seed.roleAssignments);
data.batchCommunity.acrs ||= ['Nusrat Jahan','Tanim Ahmed'];
data.batchCommunities ||= [];
data.batchMembers ||= [];
data.batchAnnouncements ||= [];
data.activeBatchId ||= null;
data.batchDataLoaded = false;
data.materials = (data.materials||[]).map(m=>({...m, communityId:m.communityId||data.batchCommunity.id, semester:m.semester||data.batchCommunity.semester, blobKey:m.blobKey||null}));
data.selectedLibraryCourse ||= 'all';
data.academicCatalog ||= {universities:[],departments:[],programs:[],terms:[],courses:[],offerings:[],enrollments:[],departmentId:null,termId:null,loaded:false};
data.personalFiles ||= [];
data.personalFileUsage ||= null;
data.personalFilesLoaded = false;
data.personalFilesLoading = false;
data.personalFilesError = null;
data.personalCalendarEvents ||= [];
data.personalCalendarLoaded = false;
data.personalCalendarLoading = false;
data.personalCalendarError = null;
function persist(){
 const snapshot={...data};
 delete snapshot.personalFiles;
 delete snapshot.personalFileUsage;
 delete snapshot.personalFilesLoaded;
 delete snapshot.personalFilesLoading;
 delete snapshot.personalFilesError;
 delete snapshot.personalCalendarEvents;
 delete snapshot.personalCalendarLoaded;
 delete snapshot.personalCalendarLoading;
 delete snapshot.personalCalendarError;
 localStorage.setItem(KEY,JSON.stringify(snapshot));
}
// Local preview files are kept in IndexedDB (not LocalStorage) so PDFs and slides can be downloaded again.
const FILE_DB='CampusSphereFiles', FILE_STORE='uploads';
function openFileDb(){return new Promise((resolve,reject)=>{if(!('indexedDB' in window))return reject(new Error('IndexedDB unavailable'));const req=indexedDB.open(FILE_DB,1);req.onupgradeneeded=()=>{if(!req.result.objectStoreNames.contains(FILE_STORE))req.result.createObjectStore(FILE_STORE)};req.onsuccess=()=>resolve(req.result);req.onerror=()=>reject(req.error)})}
async function storeLocalFile(key,file){const db=await openFileDb();return new Promise((resolve,reject)=>{const tx=db.transaction(FILE_STORE,'readwrite');tx.objectStore(FILE_STORE).put(file,key);tx.oncomplete=()=>{db.close();resolve(true)};tx.onerror=()=>{db.close();reject(tx.error)}})}
async function readLocalFile(key){const db=await openFileDb();return new Promise((resolve,reject)=>{const tx=db.transaction(FILE_STORE,'readonly'),req=tx.objectStore(FILE_STORE).get(key);req.onsuccess=()=>{db.close();resolve(req.result||null)};req.onerror=()=>{db.close();reject(req.error)}})}
async function removeLocalFile(key){try{const db=await openFileDb();await new Promise((resolve,reject)=>{const tx=db.transaction(FILE_STORE,'readwrite');tx.objectStore(FILE_STORE).delete(key);tx.oncomplete=resolve;tx.onerror=()=>reject(tx.error)});db.close()}catch(e){/* Local metadata can still be removed if browser storage is unavailable. */}}
function formatBytes(bytes=0){if(bytes<1024)return bytes+' B';if(bytes<1024*1024)return (bytes/1024).toFixed(0)+' KB';return (bytes/1024/1024).toFixed(1)+' MB'}
function activeBatchRole(){return String(data.activeBatch?.membershipRole||'STUDENT').toUpperCase()}
function canManageBatch(){
 if(window.CampusSphereAuth?.isLive())return data.role==='admin'||['CR','ACR'].includes(activeBatchRole());
 return ['cr','acr','admin'].includes(data.role)
}
function canAssignBatchRoles(){return data.role==='admin'}
function canManageCourse(code){if(data.role==='admin')return true;if(canManageBatch())return data.courses.some(c=>c.code===code);return false}
function isMaterialSaved(id){return data.savedMaterials.some(x=>x.materialId===id)}
function esc(v=''){return String(v).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}
function courseName(code){const c=data.courses.find(x=>x.code===code);return c?`${c.code} · ${c.name}`:code}
function initials(s){return (s||'CS').split(' ').map(x=>x[0]).join('').slice(0,2).toUpperCase()}
function toast(msg){const el=document.createElement('div');el.className='toast';el.textContent=msg;document.getElementById('toastRegion').append(el);setTimeout(()=>el.remove(),3000)}
function nav(page){document.querySelectorAll('.page').forEach(p=>p.classList.toggle('active',p.id===`page-${page}`));document.querySelectorAll('.nav-link[data-page]').forEach(b=>b.classList.toggle('active',b.dataset.page===page));renderPage(page);document.getElementById('sidebar').classList.remove('open');window.location.hash=page}
function heading(title,sub,button=''){return `<div class="page-heading"><div><div class="eyebrow">CAMPUSSPHERE / ${esc(data.role.toUpperCase())}</div><h1>${title}</h1><p>${sub}</p></div>${button}</div>`}
function stat(value,label,icon,cls=''){return `<div class="stat-card"><div class="stat-icon ${cls}">${icon}</div><div><strong>${value}</strong><span>${label}</span></div></div>`}
function courseRows(){return data.courses.map(c=>`<div class="course-row"><div class="course-code">${c.code.split('-')[1]}</div><div class="row-main"><strong>${esc(c.code)}</strong><span>${esc(c.name)}</span></div><span class="row-meta">›</span></div>`).join('')}
function announcementRows(limit=5){return [...data.announcements].sort((a,b)=>(b.id-a.id)).slice(0,limit).map(a=>`<div class="announcement-row"><div class="bullet-icon">${a.type==='Class Test'?'▦':a.type==='Assignment'?'▤':a.type==='Exam'?'♙':'⚑'}</div><div class="row-main"><strong>${esc(a.title)}</strong><span>${esc(a.course)} · ${esc(a.topic||a.type)}</span></div><div class="row-meta">${esc(a.status)}</div></div>`).join('')}
function taskRows(limit=5){return data.tasks.slice(0,limit).map(t=>`<div class="task-row"><input class="task-check" type="checkbox" data-task="${t.id}" ${t.done?'checked':''}><div class="row-main"><strong class="${t.done?'muted':''}" style="${t.done?'text-decoration:line-through':''}">${esc(t.title)}</strong><span>${esc(t.course)} · Due ${esc(t.due)}</span></div><span class="tag ${t.priority==='High'?'red':t.priority==='Medium'?'orange':'green'}">${t.done?'Done':t.priority}</span></div>`).join('')}
function miniCalendar(){const days=['S','M','T','W','T','F','S'];const nums=[29,30,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,1,2];const eventDays=[10,12,15,20];return `<div class="calendar-grid">${days.map(d=>`<span class="day-head">${d}</span>`).join('')}${nums.map(n=>`<span class="${n===10?'today':''} ${eventDays.includes(n)?'has-event':''}">${n}</span>`).join('')}</div>`}
function renderDashboard(){const openTasks=data.tasks.filter(t=>!t.done).length;const countEvents=data.announcements.filter(a=>a.status!=='Cancelled').length;return `${`<div class="dashboard-hero"><div class="eyebrow" style="color:#d7d2ff">YOUR ACADEMIC HOME</div><h1>Welcome back, ${esc(data.name)} ✦</h1><p>Your university life, courses and deadlines — together in one workspace.</p><div class="hero-actions"><button class="btn" data-action="add-note">＋ Quick Note</button><button class="btn" data-action="add-task">☑ Add Task</button><button class="btn" data-page="calendar">▦ View Calendar</button><button class="btn" data-page="cr-announcement" ${!canManageBatch()?'disabled title="Only appointed CR/ACR roles can publish"':''}>✎ Create Announcement</button></div></div>`}
<div class="grid stats-grid">${stat(data.courses.length,'My Courses','▱')}${stat(openTasks,'Pending Tasks','☑','blue')}${stat(data.announcements.filter(a=>a.type==='Class Test'||a.type==='Exam').length,'Tests & Exams','♙','green')}${stat(data.announcements.length,'Announcements','⚑','orange')}</div>
<div class="grid two-col"><div class="panel"><div class="panel-head"><h3 class="panel-title">My Courses</h3><button class="text-link" data-page="courses">View all →</button></div>${courseRows()}</div><div class="panel"><div class="panel-head"><h3 class="panel-title">Recent Announcements</h3><button class="text-link" data-page="feed">View feed →</button></div>${announcementRows(4)}</div></div>
${renderBatchDashboardShortcut()}<div class="grid dashboard-lower" style="margin-top:15px"><div class="panel"><div class="panel-head"><h3 class="panel-title">My Tasks</h3><button class="text-link" data-page="tasks">See all →</button></div>${taskRows(4)}</div><div class="panel"><div class="panel-head"><h3 class="panel-title">Academic Calendar</h3><button class="text-link" data-page="calendar">Open →</button></div><div style="display:flex;justify-content:space-between;margin:0 0 8px;font-weight:700;font-size:12px"><span>December 2026</span><span class="muted">Monthly view</span></div>${miniCalendar()}<div class="event-row"><span class="tag red">Dec 15</span><div class="row-main"><strong>CT 1 – ETE-3522</strong><span>10:00 AM</span></div></div></div><div class="panel"><div class="panel-head"><h3 class="panel-title">Connected Services</h3><button class="text-link" data-page="integrations">Manage →</button></div><div class="integration-card" style="margin-bottom:9px"><div class="integration-logo">△</div><div class="row-main"><strong>Google Drive</strong><span>Not connected</span></div><span class="tag orange">Connect</span></div><div class="integration-card"><div class="integration-logo">➤</div><div class="row-main"><strong>Telegram</strong><span>Not connected</span></div><span class="tag orange">Connect</span></div></div></div>`}
function renderProfile(){
 const verified=!!(data.profile&&data.profile.role);
 return `${heading('My Profile','Manage your display name and view your academic identity.')}
 <div class="grid two-col">
  <div class="panel">
   <div style="display:flex;align-items:center;gap:14px;margin-bottom:20px">
    <div class="avatar" style="width:60px;height:60px;font-size:20px">${initials(data.name)}</div>
    <div><h2 style="margin:0 0 4px;font:700 18px 'Plus Jakarta Sans'">${esc(data.name)}</h2><span class="muted">${esc(data.studentId||'Student ID not provided')} · ${esc(data.department||'Department not assigned')}</span></div>
   </div>
   <div class="form-grid">
    <div class="field full"><label>Full name</label><input id="profileName" maxlength="100" value="${esc(data.name)}"></div>
    <div class="field"><label>Student ID</label><input value="${esc(data.studentId||'Not assigned')}" disabled></div>
    <div class="field"><label>Department</label><input value="${esc(data.department||'Not assigned')}" disabled></div>
    <div class="field"><label>Academic level</label><input value="${esc(data.semester||'Not assigned')}" disabled></div>
    <div class="field"><label>Account role</label><input value="${esc(data.profile?.role||'STUDENT')}" disabled></div>
   </div>
   <div class="form-actions"><button class="btn btn-primary" data-action="save-profile">Save display name</button></div>
  </div>
  <div class="panel"><h3 class="panel-title">Academic identity</h3>
   <p class="muted small">Student ID, department and semester may be entered during registration and are not treated as verified university records. Official administrator access comes only from an explicit authorised department assignment. Only your display name can be edited here.</p>
   <div class="notice-box">${verified?'Your account is authenticated. Your academic registration details still require institutional verification.':'This is a local demo profile. Sign in to access your account.'}</div>
  </div>
 </div>`;
}
function renderNotes(){
 const liveMode=!!window.CampusSphereAuth?.isLive();
 const sharedNotes=liveMode?data.notes.filter(n=>!!n.sourceMaterialId):[];
 const personalNotes=liveMode?data.notes.filter(n=>!n.sourceMaterialId):data.notes;
 let html=heading('My Notes & Saved Materials','Your private notes plus the course resources you chose to keep.', '<button class="btn btn-primary" data-action="add-note">＋ New Note</button>');
 html+='<div class="section-heading"><h2>My personal notes</h2><span class="tag">Private</span></div><div class="grid three-col">';
 html+=personalNotes.map(n=>'<div class="panel"><div class="panel-head"><span class="tag">'+esc(n.course)+'</span><button class="text-link" data-action="edit-note" data-id="'+esc(n.id)+'">Edit</button></div><h3 class="panel-title">'+esc(n.title)+'</h3><p class="muted" style="font-size:12px;line-height:1.6;min-height:55px">'+esc(n.body)+'</p><div class="panel-head" style="margin:12px 0 0"><span class="small muted">Updated '+esc(n.updated)+'</span><button class="action-link" data-action="delete-note" data-id="'+esc(n.id)+'">Delete</button></div></div>').join('')||'<div class="empty-state">No personal notes yet. Create your first note.</div>';
 html+='</div><div class="section-heading saved-heading"><div><h2>Saved from communities</h2><p class="muted small">One-click saves are organized automatically by course. Shared files are referenced, not duplicated.</p></div><span class="tag green">'+(liveMode?sharedNotes.length:data.savedMaterials.length)+' saved</span></div>';
 if(liveMode){
  const grouped={};
  sharedNotes.forEach(n=>{const code=n.course||'Other';(grouped[code]||(grouped[code]=[])).push(n)});
  const codes=Object.keys(grouped).sort();
  html+=codes.map(code=>'<div class="panel course-saved-panel"><div class="panel-head"><div><h3 class="panel-title">'+esc(code)+'</h3><span class="small muted">'+grouped[code].length+' saved resources</span></div></div>'+grouped[code].map(n=>'<div class="material-row"><div class="bullet-icon">▤</div><div class="row-main"><strong>'+esc(n.title)+'</strong><span>Shared batch material · Saved '+esc(n.updated||'Recently')+'</span></div><button class="action-link" data-action="open-saved-material" data-id="'+esc(n.sourceMaterialId)+'">Download</button><button class="action-link" data-action="delete-note" data-id="'+esc(n.id)+'">Remove</button></div>').join('')+'</div>').join('')||'<div class="empty-state saved-empty">No community materials saved yet. Open Batch Community and use “Save to My Notes”.</div>';
 }else{
  const savedByCourse=data.courses.map(c=>({course:c,items:data.savedMaterials.filter(x=>x.course===c.code)})).filter(x=>x.items.length);
  html+=savedByCourse.map(group=>'<div class="panel course-saved-panel"><div class="panel-head"><div><h3 class="panel-title">'+esc(group.course.code)+' · '+esc(group.course.name)+'</h3><span class="small muted">'+group.items.length+' saved resources</span></div></div>'+group.items.map(x=>{const m=data.materials.find(y=>y.id===x.materialId);return '<div class="material-row"><div class="bullet-icon">▤</div><div class="row-main"><strong>'+esc(x.title)+'</strong><span>'+esc(x.category)+' · Saved '+esc(x.savedAt)+' · '+esc(x.sourceName||'Semester Community')+'</span></div>'+(m&&m.blobKey?'<button class="action-link" data-action="download-material" data-id="'+esc(m.id)+'">Download</button>':'')+'<button class="action-link" data-action="unsave-material" data-id="'+esc(x.materialId)+'">Remove</button></div>'}).join('')+'</div>').join('')||'<div class="empty-state saved-empty">No community materials saved yet. Open Batch Community or Materials Library and use “Save to My Notes”.</div>';
 }
 return html;
}
function renderTasks(){return `${heading('My Tasks','Assignments, lab reports and study goals in one place.',`<button class="btn btn-primary" data-action="add-task">＋ Add Task</button>`)}<div class="panel"><div class="panel-head"><h3 class="panel-title">Task list</h3><span class="tag">${data.tasks.filter(t=>!t.done).length} open tasks</span></div>${data.tasks.map(t=>`<div class="task-row"><input type="checkbox" class="task-check" data-task="${t.id}" ${t.done?'checked':''}><div class="row-main"><strong style="${t.done?'text-decoration:line-through;color:#8992a7':''}">${esc(t.title)}</strong><span>${esc(t.course)} · Deadline ${esc(t.due)}</span></div><span class="tag ${t.priority==='High'?'red':t.priority==='Medium'?'orange':'green'}">${esc(t.priority)}</span><button class="action-link" data-action="delete-task" data-id="${t.id}">Delete</button></div>`).join('')}</div>`}
function batchAnnouncementActions(announcement){
 if(!canManageBatch()||String(announcement.status||'').toUpperCase()==='CANCELLED')return '';
 return '<div class="group-inline-actions"><button class="action-link" data-action="edit-batch-announcement" data-id="'+esc(announcement.id)+'">Edit</button><button class="action-link danger-link" data-action="cancel-batch-announcement" data-id="'+esc(announcement.id)+'">Cancel</button></div>';
}
async function loadPersonalCalendarEvents(){
 if(!window.CampusSphereAuth?.isLive()||data.personalCalendarLoading)return;
 data.personalCalendarLoading=true;data.personalCalendarError=null;
 const page=document.getElementById('page-calendar');
 if(page&&page.classList.contains('active'))page.innerHTML=renderCalendar();
 try{
  const events=await window.CampusSphereAuth.listPersonalCalendarEvents();
  data.personalCalendarEvents=Array.isArray(events)?events:[];
  data.personalCalendarLoaded=true;
 }catch(err){
  data.personalCalendarError=err.message||'Could not load your personal calendar.';
 }finally{
  data.personalCalendarLoading=false;
  if(page&&page.classList.contains('active'))page.innerHTML=renderCalendar();
 }
}
function personalCalendarEventActions(event){
 return '<div class="group-inline-actions"><button class="action-link" data-action="edit-personal-calendar-event" data-id="'+esc(event.id)+'">Edit</button><button class="action-link danger-link" data-action="delete-personal-calendar-event" data-id="'+esc(event.id)+'">Delete</button></div>';
}
function renderCalendar(){
 if(window.CampusSphereAuth?.isLive()){
  const events=(data.personalCalendarEvents||[]).slice().sort((a,b)=>
   String(a.eventDate+' '+(a.startTime||'00:00')).localeCompare(String(b.eventDate+' '+(b.startTime||'00:00'))));
  const batchEvents=(data.batchDataLoaded?(data.batchAnnouncements||[]).filter(a=>a.eventDate&&String(a.status||'').toUpperCase()!=='CANCELLED'):[])
   .slice().sort((a,b)=>String(a.eventDate+' '+(a.startTime||'00:00')).localeCompare(String(b.eventDate+' '+(b.startTime||'00:00'))));
  const today=new Date().toISOString().slice(0,10);
  const upcoming=events.filter(e=>String(e.eventDate)>=today);
  const fmtDate=value=>new Date(value+'T00:00:00').toLocaleDateString(undefined,{day:'numeric',month:'short',year:'numeric'});
  const fmtTime=e=>e.startTime?(e.startTime.slice(0,5)+(e.endTime?' – '+e.endTime.slice(0,5):'')):'All day';
  const ownRows=events.map(e=>'<div class="event-row"><div class="bullet-icon">▦</div><div class="row-main"><strong>'+esc(e.title)+'</strong><span>'+esc(fmtDate(e.eventDate))+' · '+esc(fmtTime(e))+' · '+esc(e.category)+'</span>'+(e.location?'<span>'+esc(e.location)+'</span>':'')+(e.description?'<span>'+esc(e.description)+'</span>':'')+'</div>'+personalCalendarEventActions(e)+'</div>').join('');
  const batchRows=batchEvents.map(e=>'<div class="event-row"><div class="bullet-icon">⚑</div><div class="row-main"><strong>'+esc(e.title)+'</strong><span>'+esc(fmtDate(e.eventDate))+' · '+esc(e.startTime?e.startTime.slice(0,5):'Time not specified')+' · '+esc(e.announcementType)+'</span>'+(e.details?'<span>'+esc(e.details)+'</span>':'')+'</div><span class="tag blue">Batch</span>'+batchAnnouncementActions(e)+'</div>').join('');
  const status=data.personalCalendarLoading?'<div class="empty-state">Loading your personal calendar…</div>':data.personalCalendarError?'<div class="notice-box">Personal calendar could not be loaded: '+esc(data.personalCalendarError)+' <button class="btn btn-light" data-action="refresh-personal-calendar">Retry</button></div>':'';
  const personalPanel='<div class="panel"><div class="panel-head"><div><h3 class="panel-title">My personal events</h3><span class="small muted">Private events visible only to your account.</span></div><span class="tag">'+events.length+' events</span></div>'+(status||'')+(ownRows||(!data.personalCalendarLoading&&!data.personalCalendarError?'<div class="empty-state">No personal events yet. Add exams, study sessions, reminders or appointments.</div>':''))+'</div>';
  const batchPanel='<div class="panel"><div class="panel-head"><div><h3 class="panel-title">Batch announcements</h3><span class="small muted">'+(data.activeBatch?esc(data.activeBatch.name):'Join a batch to see shared events.')+'</span></div><span class="tag">'+batchEvents.length+' events</span></div>'+(batchRows||'<div class="empty-state">No upcoming or scheduled batch announcements.</div>')+'</div>';
  return heading('Academic Calendar','Your private schedule alongside official batch events.','<button class="btn btn-light" data-action="refresh-personal-calendar">↻ Refresh</button><button class="btn btn-primary" data-action="add-personal-calendar-event">＋ Add event</button>')
   +'<div class="grid stats-grid">'+stat(events.length,'My events','▦')+stat(upcoming.length,'Upcoming personal events','◷','blue')+stat(batchEvents.length,'Batch events','⚑','green')+stat('Private','Personal event visibility','🔒','orange')+'</div>'
   +'<div class="grid two-col">'+personalPanel+batchPanel+'</div>';
 }
 const events=[...data.announcements.filter(a=>a.status!=='Cancelled'),...data.events];
 return heading('Calendar & Timetable','Your personal schedule and official course events.')+'<div class="grid two-col"><div class="panel"><div class="panel-head"><h3 class="panel-title">December 2026</h3><span class="tag">Month view</span></div>'+miniCalendar()+'<div class="notice-box" style="margin-top:15px">Demo calendar preview.</div></div><div class="panel"><div class="panel-head"><h3 class="panel-title">Upcoming academic events</h3><span class="tag">'+events.length+' events</span></div>'+events.map(e=>'<div class="event-row"><div class="bullet-icon">▦</div><div class="row-main"><strong>'+esc(e.title)+'</strong><span>'+esc(e.course)+' · '+esc(e.date)+' · '+esc(e.start||'')+'</span></div><span class="tag">'+esc(e.type)+'</span></div>').join('')+'</div></div>';
}

function showPersonalCalendarEventModal(eventId=null){
 if(!window.CampusSphereAuth?.isLive())return toast('Sign in to save personal calendar events.');
 const existing=eventId?(data.personalCalendarEvents||[]).find(e=>String(e.id)===String(eventId)):null;
 if(eventId&&!existing)return toast('Calendar event not found. Refresh and try again.');
 const value=field=>esc(existing?.[field]??'');
 const category=existing?.category||'PERSONAL';
 modal('<div class="modal-head"><h2>'+(existing?'Edit personal event':'Add personal event')+'</h2><button class="close-btn" onclick="closeModal()">×</button></div>'+
 '<div class="form-grid"><div class="field full"><label>Event title</label><input id="personalEventTitle" maxlength="180" value="'+value('title')+'" placeholder="e.g. ETE-3522 Class Test" required></div>'+
 '<div class="field"><label>Category</label><select id="personalEventCategory">'+
 ['PERSONAL','STUDY','EXAM','REMINDER'].map(x=>'<option value="'+x+'" '+(x===category?'selected':'')+'>'+({PERSONAL:'Personal',STUDY:'Study session',EXAM:'Exam / test',REMINDER:'Reminder'}[x])+'</option>').join('')+
 '</select></div><div class="field"><label>Date</label><input id="personalEventDate" type="date" value="'+value('eventDate')+'" required></div>'+
 '<div class="field"><label>Start time (optional)</label><input id="personalEventStart" type="time" value="'+value('startTime').slice(0,5)+'"></div>'+
 '<div class="field"><label>End time (optional)</label><input id="personalEventEnd" type="time" value="'+value('endTime').slice(0,5)+'"></div>'+
 '<div class="field full"><label>Location (optional)</label><input id="personalEventLocation" maxlength="180" value="'+value('location')+'" placeholder="e.g. ETE Lab or Online"></div>'+
 '<div class="field full"><label>Description (optional)</label><textarea id="personalEventDescription" maxlength="2000" placeholder="Add notes or preparation details">'+value('description')+'</textarea></div></div>'+
 '<div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" data-action="save-personal-calendar-event" data-id="'+(existing?esc(existing.id):'')+'">'+(existing?'Save changes':'Save event')+'</button></div>');
}
window.savePersonalCalendarEvent=async function(eventId=null){
 if(!window.CampusSphereAuth?.isLive())return toast('Sign in to save personal calendar events.');
 const payload={
  title:getVal('personalEventTitle'),category:getVal('personalEventCategory'),
  eventDate:getVal('personalEventDate'),startTime:getVal('personalEventStart')||null,
  endTime:getVal('personalEventEnd')||null,location:getVal('personalEventLocation'),
  description:getVal('personalEventDescription')
 };
 if(!payload.title||!payload.eventDate)return toast('Enter an event title and date.');
 if(payload.startTime&&payload.endTime&&payload.endTime<payload.startTime)return toast('End time must be after start time.');
 try{
  if(eventId)await window.CampusSphereAuth.updatePersonalCalendarEvent(eventId,payload);
  else await window.CampusSphereAuth.createPersonalCalendarEvent(payload);
  await loadPersonalCalendarEvents();
  closeModal();renderPage('calendar');
  toast(eventId?'Personal event updated.':'Personal event saved.');
 }catch(err){toast(err.message)}
};
window.deletePersonalCalendarEvent=async function(eventId){
 const event=(data.personalCalendarEvents||[]).find(e=>String(e.id)===String(eventId));
 if(!event)return toast('Calendar event not found.');
 if(!confirm('Delete "'+event.title+'" from your personal calendar?'))return;
 try{
  await window.CampusSphereAuth.deletePersonalCalendarEvent(eventId);
  await loadPersonalCalendarEvents();
  renderPage('calendar');
  toast('Personal event deleted.');
 }catch(err){toast(err.message)}
};
window.refreshPersonalCalendar=async function(){
 data.personalCalendarLoaded=false;
 await loadPersonalCalendarEvents();
 if(document.getElementById('page-calendar')?.classList.contains('active'))renderPage('calendar');
};
function renderFiles(){
 if(window.CampusSphereAuth?.isLive()){
  const files=data.personalFiles||[];
  const fallbackUsed=files.reduce((sum,file)=>sum+(Number(file.sizeBytes)||0),0);
  const usage=data.personalFileUsage||{};
  const total=Number(usage.usedBytes??fallbackUsed);
  const quota=Number(usage.quotaBytes)||250*1024*1024;
  const available=Math.max(0,Number(usage.availableBytes??(quota-total)));
  const percent=Math.max(0,Math.min(100,Number(usage.usagePercent??(total*100/quota))));
  const rows=files.map(file=>'<div class="material-row"><div class="bullet-icon">▤</div><div class="row-main"><strong>'+esc(file.fileName)+'</strong><span>'+esc(file.category)+' · '+esc(formatBytes(Number(file.sizeBytes)||0))+' · '+esc(new Date(file.createdAt).toLocaleDateString())+'</span>'+(file.description?'<span>'+esc(file.description)+'</span>':'')+'</div><span class="tag">'+esc((file.mimeType||'FILE').split('/').pop().toUpperCase())+'</span><button class="btn btn-light" data-action="download-personal-file" data-id="'+esc(file.id)+'">Download</button><button class="action-link" data-action="delete-personal-file" data-id="'+esc(file.id)+'">Delete</button></div>').join('');
  const status=data.personalFilesLoading?'<div class="empty-state">Loading your private files…</div>':data.personalFilesError?'<div class="notice-box">Private file storage is not available yet: '+esc(data.personalFilesError)+' <button class="btn btn-light" data-action="refresh-personal-files">Retry</button></div>':'';
  const meter='<div class="storage-quota"><div class="panel-head"><strong>Personal storage</strong><span>'+esc(formatBytes(total))+' of '+esc(formatBytes(quota))+' used</span></div><div class="storage-quota-track" role="progressbar" aria-label="Personal storage used" aria-valuemin="0" aria-valuemax="100" aria-valuenow="'+Math.round(percent)+'"><div class="storage-quota-fill" style="width:'+percent.toFixed(1)+'%"></div></div><div class="panel-head"><span class="small muted">'+percent.toFixed(1)+'% used</span><span class="small muted">'+esc(formatBytes(available))+' available</span></div></div>';
  return heading('My Files','Private files stored in your personal CampusSphere account.','<button class="btn btn-light" data-action="refresh-personal-files">↻ Refresh</button>'+(data.personalFilesLoaded&&!data.personalFilesError&&available>0?'<button class="btn btn-primary" data-action="add-personal-file">↑ Upload file</button>':'<button class="btn btn-primary" disabled title="Storage is full or private storage is not ready">↑ Upload file</button>'))
   +'<div class="grid stats-grid">'+stat(files.length,'Personal files','▤')+stat(formatBytes(total),'Storage used','▦','blue')+stat(formatBytes(available),'Available','⬆','green')+stat('25 MB','Maximum per file','⌑','orange')+'</div>'
   +(status||'')
   +'<div class="panel">'+meter+'<div class="panel-head"><h3 class="panel-title">Private documents</h3><span class="tag">Only you can access these files</span></div>'+(rows||(!data.personalFilesLoading&&!data.personalFilesError?'<div class="empty-state">No personal files yet. Upload lecture notes, assignments, reports or reference documents to your private workspace.</div>':''))+'</div>'
   +'<div class="notice-box" style="margin-top:12px">Files are stored in a private bucket. Downloads use short-lived signed links. Supported formats include PDF, Office documents, images, text files and ZIP archives. Maximum 25 MB per file and 250 MiB total per account.</div>';
 }
 return `${heading('My Files','Your private academic documents and Drive links.',`<button class="btn btn-primary" data-action="demo-upload">↑ Add file</button>`)}<div class="notice-box" style="margin-bottom:14px">Demo mode: file records can be added for preview, but actual cloud upload is not connected.</div><div class="panel"><div class="panel-head"><h3 class="panel-title">Personal documents</h3><span class="tag">Private workspace</span></div>${data.files.map(f=>`<div class="material-row"><div class="bullet-icon">▤</div><div class="row-main"><strong>${esc(f.name)}</strong><span>${esc(f.size)} · Added ${esc(f.date)}</span></div><button class="action-link" data-action="delete-file" data-id="${f.id}">Remove</button></div>`).join('')||'<div class="empty-state">No personal files added in this preview.</div>'}</div>`;
}
function personalFileMime(file){
 const allowed=new Set(['application/pdf','application/msword','application/vnd.openxmlformats-officedocument.wordprocessingml.document','application/vnd.ms-powerpoint','application/vnd.openxmlformats-officedocument.presentationml.presentation','application/vnd.ms-excel','application/vnd.openxmlformats-officedocument.spreadsheetml.sheet','image/png','image/jpeg','text/plain','application/zip','application/x-zip-compressed']);
 if(file.type&&allowed.has(file.type.toLowerCase()))return file.type.toLowerCase();
 const ext=(file.name.split('.').pop()||'').toLowerCase();
 const byExtension={pdf:'application/pdf',doc:'application/msword',docx:'application/vnd.openxmlformats-officedocument.wordprocessingml.document',ppt:'application/vnd.ms-powerpoint',pptx:'application/vnd.openxmlformats-officedocument.presentationml.presentation',xls:'application/vnd.ms-excel',xlsx:'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',png:'image/png',jpg:'image/jpeg',jpeg:'image/jpeg',txt:'text/plain',zip:'application/zip'};
 return byExtension[ext]||'';
}
function safePersonalFileName(name){
 let value=String(name||'').normalize('NFKD').replace(/[^A-Za-z0-9 _.,'!&$@=;:+?()\-]/g,'_').replace(/\s+/g,'_').replace(/\.\.+/g,'.').replace(/^\.+/,'');
 value=value.slice(0,255);
 return value||'personal-file';
}
function newPersonalFileUuid(){
 if(window.crypto&&typeof window.crypto.randomUUID==='function')return window.crypto.randomUUID();
 const bytes=new Uint8Array(16);window.crypto.getRandomValues(bytes);
 bytes[6]=(bytes[6]&15)|64;bytes[8]=(bytes[8]&63)|128;
 const hex=Array.from(bytes,b=>b.toString(16).padStart(2,'0')).join('');
 return hex.slice(0,8)+'-'+hex.slice(8,12)+'-'+hex.slice(12,16)+'-'+hex.slice(16,20)+'-'+hex.slice(20);
}
async function loadPersonalFiles(){
 if(!window.CampusSphereAuth?.isLive()||data.personalFilesLoading)return;
 data.personalFilesLoading=true;data.personalFilesError=null;
 const page=document.getElementById('page-files');
 if(page&&page.classList.contains('active'))page.innerHTML=renderFiles();
 try{
  const results=await Promise.all([
   window.CampusSphereAuth.listPersonalFiles(),
   window.CampusSphereAuth.getPersonalFileUsage()
  ]);
  data.personalFiles=Array.isArray(results[0])?results[0]:[];
  data.personalFileUsage=results[1]||null;
  data.personalFilesLoaded=true;
 }catch(err){
  data.personalFilesError=err.message||'Could not load private files.';
 }finally{
  data.personalFilesLoading=false;
  if(page&&page.classList.contains('active'))page.innerHTML=renderFiles();
 }
}
function showPersonalFileModal(){
 modal('<div class="modal-head"><h2>Upload a personal file</h2><button class="close-btn" onclick="closeModal()">×</button></div><p class="muted small">Files are private to your account. Maximum file size: 25 MB. Total account storage: 250 MiB.</p><form id="personalFileForm"><div class="form-grid"><div class="field full"><label>Choose file</label><input id="personalFileInput" type="file" accept=".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.png,.jpg,.jpeg,.txt,.zip" required></div><div class="field"><label>Category</label><select id="personalFileCategory"><option>Personal Document</option><option>Lecture Notes</option><option>Assignment</option><option>Lab Report</option><option>Project Resource</option><option>Reference</option><option>Other</option></select></div><div class="field full"><label>Description (optional)</label><textarea id="personalFileDescription" maxlength="2000" placeholder="Add a short description"></textarea></div></div><div class="form-actions"><button class="btn btn-outline" type="button" onclick="closeModal()">Cancel</button><button class="btn btn-primary" id="personalFileSubmit" type="submit">Upload privately</button></div></form>');
}
async function uploadPersonalFile(event){
 event?.preventDefault();
 if(!window.CampusSphereAuth?.isLive())return toast('Sign in to upload private files.');
 const input=document.getElementById('personalFileInput'),file=input?.files?.[0];
 if(!file)return toast('Choose a file to upload.');
 if(file.size<=0||file.size>25*1024*1024)return toast('Choose a file between 1 byte and 25 MB.');
 const quota=Number(data.personalFileUsage?.quotaBytes)||250*1024*1024;
 const available=Number(data.personalFileUsage?.availableBytes??(quota-(Number(data.personalFileUsage?.usedBytes)||0)));
 if(file.size>available)return toast('This file exceeds your remaining personal storage. Delete older files or choose a smaller file.');
 const mimeType=personalFileMime(file);
 if(!mimeType)return toast('This file type is not supported.');
 const ownerId=window.CampusSphereAuth.userId();
 if(!ownerId)return toast('Your account session is unavailable. Sign in again.');
 const id=newPersonalFileUuid(),fileName=safePersonalFileName(file.name);
 const storagePath=ownerId+'/'+id+'/'+fileName;
 const button=document.getElementById('personalFileSubmit');
 if(button){button.disabled=true;button.textContent='Uploading…'}
 let objectUploaded=false;
 try{
  await window.CampusSphereAuth.uploadPersonalFileObject(storagePath,file,mimeType);
  objectUploaded=true;
  await window.CampusSphereAuth.createPersonalFile({
   id:id,fileName:fileName,mimeType:mimeType,sizeBytes:file.size,
   category:getVal('personalFileCategory')||'Personal Document',
   description:getVal('personalFileDescription')||'',storagePath:storagePath
  });
  closeModal();data.personalFilesLoaded=false;await loadPersonalFiles();
  toast('Private file uploaded successfully.');
 }catch(err){
  if(objectUploaded){try{await window.CampusSphereAuth.removePersonalFileObject(storagePath)}catch(cleanupError){/* Keep the original failure visible; the orphan remains owner-scoped. */}}
  if(button){button.disabled=false;button.textContent='Upload privately'}
  toast(err.message||'File upload failed.');
 }
}
async function downloadPersonalFile(id){
 const file=(data.personalFiles||[]).find(item=>String(item.id)===String(id));
 if(!file)return toast('The personal file record was not found.');
 try{
  const url=await window.CampusSphereAuth.downloadPersonalFileUrl(file.storagePath);
  const link=document.createElement('a');link.href=url;link.target='_blank';link.rel='noopener noreferrer';link.download=file.fileName;document.body.append(link);link.click();link.remove();
 }catch(err){toast(err.message||'The private file could not be downloaded.')}
}
async function deletePersonalFile(id){
 const file=(data.personalFiles||[]).find(item=>String(item.id)===String(id));
 if(!file)return toast('The personal file record was not found.');
 if(!confirm('Permanently delete '+file.fileName+'?'))return;
 try{
  await window.CampusSphereAuth.removePersonalFileObject(file.storagePath);
  await window.CampusSphereAuth.deletePersonalFile(id);
  data.personalFilesLoaded=false;await loadPersonalFiles();
  toast('Personal file deleted.');
 }catch(err){toast(err.message||'The file could not be deleted.')}
}
function renderCourses(){
 if(window.CampusSphereAuth?.isLive()){
  return heading('My Courses',data.activeBatch?'Courses in '+data.activeBatch.name+'.':'Join a batch community to see your course list.')
   +'<div class="grid two-col">'+data.courses.map(c=>'<div class="panel"><div class="panel-head"><span class="course-code">'+esc(String(c.code||'').split('-').pop())+'</span><span class="tag green">Batch course</span></div><h3 class="panel-title">'+esc(c.code)+' — '+esc(c.name)+'</h3><p class="muted small">'+esc(c.description||'No course description provided.')+'</p><div class="panel-head" style="margin:14px 0 0"><span class="small muted">'+c.members+' batch members · CR: '+esc(c.cr)+'</span><button class="btn btn-light" data-action="open-course" data-id="'+esc(c.id)+'">Open course →</button></div></div>').join('')+'</div>'
   +(data.courses.length?'':'<div class="panel empty-state">No courses have been added to this batch yet. The appointed CR, ACR or administrator can add the course list.</div>');
 }
 return `${heading('My Courses','Your course communities and academic workspaces.')}<div class="grid two-col">${data.courses.map(c=>`<div class="panel"><div class="panel-head"><span class="course-code">${c.code.split('-')[1]}</span><span class="tag green">Joined</span></div><h3 class="panel-title">${esc(c.code)} — ${esc(c.name)}</h3><p class="muted small">Instructor: ${esc(c.teacher)}</p><div class="panel-head" style="margin:14px 0 0"><span class="small muted">${c.members} members · CR: ${esc(c.cr)}</span><button class="btn btn-light" data-action="open-course" data-id="${c.id}">Open course →</button></div></div>`).join('')}</div>`;
}
function renderGroups(){
 if(window.CampusSphereAuth?.isLive()){
  const groups=data.groups||[];
  const cards=groups.map(g=>{
   const typeLabel=g.groupType==='PROJECT'?'Project Group':g.groupType==='EXAM_PREPARATION'?'Exam Preparation':'Study Group';
   const privateGroup=g.visibility==='INVITE_ONLY';
   const canModerate=studyGroupIsModerator(g);
   const action=g.memberRole==='NOT_JOINED'
    ? (canModerate
       ? '<button class="btn btn-light" data-action="group-open" data-id="'+esc(g.id)+'">Moderate group</button>'
       : '<button class="btn btn-primary" data-action="group-join" data-id="'+esc(g.id)+'">Join group</button>')
    : '<button class="btn btn-light" data-action="group-open" data-id="'+esc(g.id)+'">Open discussions</button>';
   const invite=g.inviteCode?'<div class="small muted" style="margin-top:8px">Invite code: <strong>'+esc(g.inviteCode)+'</strong></div>':'';
   return '<div class="panel"><div class="panel-head"><span class="tag">'+esc(typeLabel)+'</span><span class="tag '+(privateGroup?'orange':'green')+'">'+(privateGroup?'Invite only':'Open to batch')+'</span></div><h3 class="panel-title">'+esc(g.name)+'</h3><p class="muted small">'+esc(g.description||'No description provided.')+'</p><div class="panel-head" style="margin-top:12px"><span class="small muted">'+g.memberCount+' members · '+esc(g.memberRole)+'</span>'+action+'</div>'+invite+'</div>';
  }).join('');
  const createButton=data.activeBatch?'<button class="btn btn-primary" data-action="create-group">＋ Create Group</button>':'';
  const headerActions=data.activeBatch?'<button class="btn btn-light" data-action="group-join-code">Join with code</button><button class="btn btn-primary" data-action="create-group">＋ Create Group</button>':'';
  return heading('Study Groups',data.activeBatch?'Collaborative spaces in '+data.activeBatch.name+'.':'Join a batch community before creating or discovering study groups.',headerActions)+
   (data.activeBatch?'<div class="notice-box" style="margin-bottom:14px">Open groups can be joined by active batch members. Invite-only groups require a group code. Discussions are visible only to their members.</div>':'')+
   '<div class="grid three-col">'+(cards||'<div class="empty-state">No study groups have been created in this batch yet.</div>')+'</div>';
 }
 return heading('Study Groups','Small private spaces for collaborative learning.','<button class="btn btn-primary" data-action="create-group">＋ Create Group</button>')+
  '<div class="grid three-col">'+data.groups.map(g=>'<div class="panel"><div class="bullet-icon" style="width:44px;height:44px;margin-bottom:12px">♧</div><h3 class="panel-title">'+esc(g.name)+'</h3><p class="muted small">'+g.members+' members · '+esc(g.kind)+'</p><div class="panel-head" style="margin:12px 0 0"><span class="tag">'+esc(g.role)+'</span><button class="action-link" data-action="group-open" data-id="'+esc(g.id)+'">Open group</button></div></div>').join('')+'</div>';
}
function renderDemoBatchCommunity(){const b=data.batchCommunity;const courseMaterials=data.courses.map(c=>({course:c,items:data.materials.filter(m=>m.course===c.code)}));const upcoming=data.announcements.filter(a=>data.courses.some(c=>c.code===a.course)&&a.status!=='Cancelled').slice(0,4);return `${heading(b.name,'The official semester workspace for shared course information, materials and announcements.',canManageBatch()?`<button class="btn btn-primary" data-action="upload-material">↑ Upload course material</button>`:'')}<div class="community-hero panel"><div><span class="tag green">Official semester community</span><h2>${esc(b.name)}</h2><p class="muted small">${esc(b.department)} · ${esc(b.semester)} · ${b.members} enrolled students</p><div class="community-staff"><span class="role-badge">♛ CR: ${esc(b.cr)}</span>${b.acrs.map(n=>`<span class="tag blue">ACR: ${esc(n)}</span>`).join('')}</div></div><div class="community-actions">${b.joined?'<span class="tag green">✓ Joined</span>':`<button class="btn btn-primary" data-action="join-batch">Join community</button>`}<button class="btn btn-light" data-page="feed">View updates</button></div></div><div class="grid stats-grid">${stat(b.members,'Semester members','♧')}${stat(data.courses.length,'Courses','▱','blue')}${stat(data.materials.length,'Shared materials','▤','green')}${stat(upcoming.length,'Recent course updates','⚑','orange')}</div><div class="grid two-col"><div class="panel"><div class="panel-head"><div><h3 class="panel-title">Semester courses</h3><span class="small muted">Each course has its own resource collection.</span></div><span class="tag">${data.courses.length} courses</span></div>${data.courses.map(c=>{const count=data.materials.filter(m=>m.course===c.code).length;return `<div class="course-row"><div class="course-code">${esc(c.code.split('-')[1])}</div><div class="row-main"><strong>${esc(c.code)} · ${esc(c.name)}</strong><span>${count} materials · ${c.members} members · CR: ${esc(c.cr)}</span></div><button class="btn btn-light" data-action="open-batch-course" data-course="${esc(c.code)}">Open</button></div>`}).join('')}</div><div class="panel"><div class="panel-head"><h3 class="panel-title">Recent semester updates</h3><button class="text-link" data-page="feed">All updates →</button></div>${upcoming.map(a=>`<div class="announcement-row"><div class="bullet-icon">${a.type==='Class Test'?'▦':'⚑'}</div><div class="row-main"><strong>${esc(a.title)}</strong><span>${esc(a.course)} · ${esc(a.date)} · ${esc(a.start||'')}</span></div><span class="tag">${esc(a.type)}</span></div>`).join('')||'<div class="empty-state">No course updates yet.</div>'}</div></div><div class="panel" style="margin-top:15px"><div class="panel-head"><div><h3 class="panel-title">Course-wise shared materials</h3><span class="small muted">Save any resource to your private My Notes with one click.</span></div><button class="text-link" data-page="library">Open full library →</button></div>${courseMaterials.map(g=>g.items.length?`<div class="course-material-group"><div class="course-material-title"><strong>${esc(g.course.code)} · ${esc(g.course.name)}</strong><span class="tag">${g.items.length} resources</span></div>${g.items.map(m=>`<div class="material-row"><div class="bullet-icon">▤</div><div class="row-main"><strong>${esc(m.title)}</strong><span>${esc(m.category)} · ${esc(m.format)} · ${esc(m.size)} · ${esc(m.uploader)}</span></div>${isMaterialSaved(m.id)?'<span class="tag green">✓ Saved</span>':`<button class="btn btn-light" data-action="save-material" data-id="${m.id}">＋ Save to My Notes</button>`}<button class="action-link" data-action="material-view" data-id="${m.id}">Details</button></div>`).join('')}</div>`:'').join('')||'<div class="empty-state">No course materials have been shared yet.</div>'}</div><div class="notice-box" style="margin-top:14px">CR and appointed ACRs manage shared resources for this semester. Students choose what to save; nothing is automatically copied into personal notes.</div>`}

function renderBatchDashboardShortcut(){
 if(window.CampusSphereAuth?.isLive()&&data.batchDataLoaded){
  const b=data.activeBatch;
  if(!b)return `<div class="panel batch-shortcut" style="margin-bottom:15px"><div class="panel-head"><div><span class="eyebrow">BATCH COMMUNITY</span><h3 class="panel-title">You haven't joined a batch yet</h3><span class="small muted">Join using an invite code or create a new community.</span></div><div class="community-actions"><button class="btn btn-outline" data-action="join-batch">Join community</button><button class="btn btn-primary" data-action="create-batch">Create community</button></div></div></div>`;
  return `<div class="panel batch-shortcut" style="margin-bottom:15px"><div class="panel-head"><div><span class="eyebrow">YOUR BATCH COMMUNITY</span><h3 class="panel-title">${esc(b.name)}</h3><span class="small muted">${esc(b.department)} · ${esc(b.semester)} · ${b.memberCount} members · ${esc(b.membershipRole)}</span></div><button class="btn btn-primary" data-page="batch-community">Open community →</button></div></div>`;
 }
 return `<div class="panel batch-shortcut" style="margin-bottom:15px"><div class="panel-head"><div><span class="eyebrow">OFFICIAL SEMESTER SPACE</span><h3 class="panel-title">${esc(data.batchCommunity.name)} Batch Community</h3><span class="small muted">${data.batchCommunity.members} students · CR ${esc(data.batchCommunity.cr)} · ${data.batchCommunity.acrs.length} ACRs</span></div><button class="btn btn-primary" data-page="batch-community">Open community →</button></div><div class="batch-course-chips">${data.courses.slice(0,4).map(c=>`<span class="tag">${esc(c.code)}</span>`).join('')}</div></div>`;
}
async function refreshLiveBatchData(preferredBatchId){
  const batches=await window.CampusSphereAuth.listBatches();
  data.batchCommunities=Array.isArray(batches)?batches:[];
  const wanted=preferredBatchId||data.activeBatchId;
  data.activeBatch=data.batchCommunities.find(b=>String(b.id)===String(wanted))||data.batchCommunities[0]||null;
  data.activeBatchId=data.activeBatch?data.activeBatch.id:null;
  const [members,announcements,notifications,studyGroups]=await Promise.all([
   data.activeBatch?window.CampusSphereAuth.listBatchMembers(data.activeBatch.id):Promise.resolve([]),
   data.activeBatch?window.CampusSphereAuth.listBatchAnnouncements(data.activeBatch.id):Promise.resolve([]),
   window.CampusSphereAuth.listNotifications(),
   data.activeBatch?window.CampusSphereAuth.listStudyGroups(data.activeBatch.id):Promise.resolve([])
  ]);
  data.batchMembers=Array.isArray(members)?members:[];
  data.groups=(Array.isArray(studyGroups)?studyGroups:[]).map(g=>({...g,members:g.memberCount,kind:g.groupType,role:g.memberRole}));
  data.batchAnnouncements=Array.isArray(announcements)?announcements:[];
  data.notifications=(Array.isArray(notifications)?notifications:[]).map(n=>({
   id:n.id,title:n.title,text:n.body||'',date:n.createdAt?n.createdAt.slice(0,10):'Recently',
   createdAt:n.createdAt,read:!!n.readAt,batchId:n.batchId,batchName:n.batchName||''
  }));
  data.announcements=data.batchAnnouncements.map(a=>({
   id:a.id,title:a.title,course:data.activeBatch?.name||'Batch Community',
   type:a.announcementType,topic:a.topic,date:a.eventDate||((a.createdAt||'').slice(0,10)),
   start:a.startTime||'',end:a.endTime||'',status:a.status,details:a.details,created:a.createdAt
  }));
  data.events=data.batchAnnouncements.filter(a=>a.eventDate).map(a=>({
   id:a.id,title:a.title,course:data.activeBatch?.name||'Batch Community',type:a.announcementType,
   date:a.eventDate,start:a.startTime||'',end:a.endTime||'',details:a.details,syllabus:a.syllabus
  }));
  if(data.activeBatch){
   const batchCourses=await window.CampusSphereAuth.listBatchCourses(data.activeBatch.id);
   const representatives=data.batchMembers.filter(m=>m.membershipRole==='CR').map(m=>m.fullName);
   data.courses=(Array.isArray(batchCourses)?batchCourses:[]).map(course=>({
    id:course.id,code:course.courseCode,name:course.courseName,
    teacher:course.instructorName||'',members:data.activeBatch.memberCount||0,
    cr:representatives[0]||'Not appointed',description:course.description||''
   }));
   if(window.CampusSphereMaterials) await window.CampusSphereMaterials.refresh(data.activeBatch);
  }else{
   data.courses=[];
   if(window.CampusSphereMaterials) await window.CampusSphereMaterials.refresh(null);
  }
  data.batchDataLoaded=true;
  persist();
  updateRoleUI();
  return data.activeBatch;
}

function renderLiveBatchCommunity(){
 const batches=data.batchCommunities||[];
 const b=data.activeBatch;
 if(!b){
  return `${heading('Batch Community','Create a new semester community or join one using an invitation code.')}`
   +`<div class="panel empty-state" style="padding:36px;text-align:center"><div class="bullet-icon" style="margin:0 auto 12px">♧</div><h3>No batch community yet</h3><p class="muted small">Your real batch membership will appear here after you create a community or join using an invite code.</p><div class="community-actions" style="justify-content:center;margin-top:16px"><button class="btn btn-outline" data-action="join-batch">Join with invite code</button><button class="btn btn-primary" data-action="create-batch">Create batch community</button></div></div>`;
 }
 const members=data.batchMembers||[];
 const staff=members.filter(m=>['CR','ACR'].includes(String(m.membershipRole).toUpperCase()));
 const announcements=data.batchAnnouncements||[];
 const picker=batches.length>1?`<div class="field" style="max-width:360px;margin-bottom:14px"><label>My communities</label><select class="control" id="batchCommunityPicker">${batches.map(x=>`<option value="${esc(x.id)}" ${String(x.id)===String(b.id)?'selected':''}>${esc(x.name)} · ${esc(x.semester)}</option>`).join('')}</select></div>`:'';
 const roleBadge=String(b.membershipRole||'STUDENT').toUpperCase();
 const actions=(canAssignBatchRoles()?'<button class="btn btn-outline" data-action="manage-batch-staff">Manage CR / ACR</button>':'')
  +(canManageBatch()?'<button class="btn btn-primary" data-action="create-batch-announcement">＋ Publish update</button>':'');
 return `${heading(b.name,'Your verified batch space for members, representatives and academic updates.',actions)}
 ${picker}
 <div class="community-hero panel"><div><span class="tag green">Live batch community</span><h2>${esc(b.name)}</h2><p class="muted small">${esc(b.department)} · ${esc(b.semester)} · ${b.memberCount} active members</p><div class="community-staff">${staff.map(m=>`<span class="role-badge">${m.membershipRole==='CR'?'♛ CR':'ACR'}: ${esc(m.fullName)}</span>`).join('')||'<span class="tag">CR / ACR not appointed yet</span>'}</div></div><div class="community-actions"><span class="tag green">✓ Joined · ${esc(roleBadge)}</span><button class="btn btn-light" data-action="copy-batch-code" data-code="${esc(b.inviteCode)}">Copy invite code</button></div><div class="batch-invite-code"><span class="small muted">Invite code</span><strong>${esc(b.inviteCode)}</strong></div></div>
 <div class="grid stats-grid">${stat(b.memberCount,'Active members','♧')}${stat(staff.filter(m=>m.membershipRole==='CR').length,'CR appointed','♛','blue')}${stat(staff.filter(m=>m.membershipRole==='ACR').length,'ACRs appointed','✓','green')}${stat(announcements.length,'Batch updates','⚑','orange')}</div>
 <div class="grid two-col"><div class="panel"><div class="panel-head"><div><h3 class="panel-title">Batch leadership</h3><span class="small muted">Appointments are assigned by an authorized administrator.</span></div></div>${staff.map(m=>`<div class="team-row"><span class="${m.membershipRole==='CR'?'role-badge':'tag blue'}">${m.membershipRole}</span><strong>${esc(m.fullName)}</strong><span class="small muted">${esc(m.studentId||m.department||'Batch member')}</span></div>`).join('')||'<div class="empty-state">No CR or ACR has been appointed yet.</div>'}</div>
 <div class="panel"><div class="panel-head"><div><h3 class="panel-title">Members</h3><span class="small muted">Only members of this batch can view this list.</span></div><span class="tag">${members.length} people</span></div>${members.map(m=>`<div class="course-row"><div class="avatar" style="width:34px;height:34px;font-size:11px">${initials(m.fullName)}</div><div class="row-main"><strong>${esc(m.fullName)}</strong><span>${esc(m.studentId||'Student')} · ${esc(m.semester||b.semester)}</span></div><span class="tag ${m.membershipRole==='CR'?'green':m.membershipRole==='ACR'?'blue':''}">${esc(m.membershipRole)}</span></div>`).join('')||'<div class="empty-state">No members yet.</div>'}</div></div>
 <div class="panel" style="margin-top:15px"><div class="panel-head"><div><h3 class="panel-title">Batch announcements</h3><span class="small muted">Updates published by the appointed CR and ACR team.</span></div>${canManageBatch()?'<button class="text-link" data-action="create-batch-announcement">Publish update →</button>':''}</div>${announcements.map(a=>`<div class="announcement-row"><div class="bullet-icon">⚑</div><div class="row-main"><strong>${esc(a.title)}</strong><span>${esc(a.announcementType)} · ${esc(a.eventDate||'No event date')} · ${esc(a.createdByName||'Representative')}</span>${a.details?`<span>${esc(a.details)}</span>`:''}</div><span class="tag ${String(a.status).toUpperCase()==='CANCELLED'?'red':''}">${esc(a.status)}</span>${batchAnnouncementActions(a)}</div>`).join('')||'<div class="empty-state">No batch announcements have been published.</div>'}</div>
 <div class="notice-box" style="margin-top:14px">Your CR/ACR role belongs to this batch only. Being a CR or ACR in another community does not grant permissions here.</div>
 ${window.CampusSphereMaterials?.renderPanel() || ''}`;
}
function renderBatchCommunity(){
 if(window.CampusSphereAuth?.isLive()&&data.batchDataLoaded)return renderLiveBatchCommunity();
 return renderDemoBatchCommunity();
}
function showBatchCreateModal(){
 modal(`<div class="modal-head"><h2>Create batch community</h2><button class="close-btn" onclick="closeModal()">×</button></div>
 <p class="muted small">Create a real community for your department and semester. You will join as a Student; a department/platform administrator appoints CR and ACR roles.</p>
 <div class="form-grid"><div class="field full"><label>Community name</label><input id="newBatchName" maxlength="160" placeholder="e.g. EEE · 5th Semester"></div><div class="field"><label>Department</label><input id="newBatchDepartment" maxlength="120" value="${esc(data.department||'')}" placeholder="e.g. EEE"></div><div class="field"><label>Semester</label><input id="newBatchSemester" maxlength="80" value="${esc(data.semester||'')}" placeholder="e.g. 5th Semester"></div><div class="field full"><label>Description (optional)</label><textarea id="newBatchDescription" maxlength="2000" placeholder="What is this community for?"></textarea></div></div>
 <div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="createBatchFromModal()">Create community</button></div>`);
}
function showBatchJoinModal(){
 modal(`<div class="modal-head"><h2>Join a batch community</h2><button class="close-btn" onclick="closeModal()">×</button></div>
 <p class="muted small">Enter the invitation code shared by your CR, ACR or batch community administrator.</p>
 <div class="field"><label>Invite code</label><input id="batchInviteCode" maxlength="16" autocomplete="off" placeholder="e.g. 8 characters"></div>
 <div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="joinBatchFromModal()">Join community</button></div>`);
}
window.createBatchFromModal=async function(){
 const payload={name:getVal('newBatchName'),department:getVal('newBatchDepartment'),semester:getVal('newBatchSemester'),description:getVal('newBatchDescription')};
 if(!payload.name||!payload.department||!payload.semester)return toast('Enter the community name, department and semester.');
 try{const created=await window.CampusSphereAuth.createBatch(payload);await refreshLiveBatchData(created.id);closeModal();renderPage('batch-community');toast('Batch community created. Share the invite code with your classmates.')}catch(err){toast(err.message)}
};
window.joinBatchFromModal=async function(){
 const code=getVal('batchInviteCode').toUpperCase();
 if(!code)return toast('Enter an invite code.');
 try{const joined=await window.CampusSphereAuth.joinBatch(code);await refreshLiveBatchData(joined.id);closeModal();renderPage('batch-community');toast('You joined '+joined.name+'.')}catch(err){toast(err.message)}
};
function showBatchAnnouncementModal(announcementId=null){
 if(!canManageBatch())return toast('Only an appointed CR/ACR or authorized administrator can manage batch announcements.');
 const existing=announcementId?(data.batchAnnouncements||[]).find(a=>String(a.id)===String(announcementId)):null;
 if(announcementId&&!existing)return toast('Announcement not found. Refresh the batch and try again.');
 window.batchAnnouncementEditingId=existing?existing.id:null;
 const value=field=>esc(existing?.[field]??'');
 const types=['General','Class','Class Test','Exam','Assignment','Deadline','Meeting'];
 if(existing?.announcementType&&!types.includes(existing.announcementType))types.push(existing.announcementType);
 const selectedType=existing?.announcementType||'General';
 modal('<div class="modal-head"><h2>'+(existing?'Edit batch announcement':'Publish batch announcement')+'</h2><button class="close-btn" onclick="closeModal()">×</button></div>'+
 '<div class="form-grid"><div class="field full"><label>Title</label><input id="batchAnnTitle" maxlength="180" value="'+value('title')+'" placeholder="e.g. Class test on Linear Block Codes"></div>'+
 '<div class="field"><label>Type</label><select id="batchAnnType">'+types.map(t=>'<option value="'+esc(t)+'" '+(t===selectedType?'selected':'')+'>'+esc(t)+'</option>').join('')+'</select></div>'+
 '<div class="field"><label>Topic (optional)</label><input id="batchAnnTopic" maxlength="180" value="'+value('topic')+'" placeholder="Topic or course"></div>'+
 '<div class="field"><label>Event date (optional)</label><input id="batchAnnDate" type="date" value="'+value('eventDate')+'"></div>'+
 '<div class="field"><label>Start time (optional)</label><input id="batchAnnStart" type="time" value="'+value('startTime').slice(0,5)+'"></div>'+
 '<div class="field"><label>End time (optional)</label><input id="batchAnnEnd" type="time" value="'+value('endTime').slice(0,5)+'"></div>'+
 '<div class="field full"><label>Syllabus / scope (optional)</label><textarea id="batchAnnSyllabus" maxlength="4000">'+value('syllabus')+'</textarea></div>'+
 '<div class="field full"><label>Details</label><textarea id="batchAnnDetails" maxlength="5000" placeholder="Add instructions or details for your batch...">'+value('details')+'</textarea></div></div>'+
 '<div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="publishBatchAnnouncement()">'+(existing?'Save changes':'Publish')+'</button></div>');
}
window.publishBatchAnnouncement=async function(){
 if(!data.activeBatch)return toast('Select a batch community first.');
 if(!canManageBatch())return toast('You are not authorized to manage announcements in this batch.');
 const payload={title:getVal('batchAnnTitle'),announcementType:getVal('batchAnnType'),topic:getVal('batchAnnTopic'),eventDate:getVal('batchAnnDate')||null,startTime:getVal('batchAnnStart')||null,endTime:getVal('batchAnnEnd')||null,syllabus:getVal('batchAnnSyllabus'),details:getVal('batchAnnDetails')};
 if(!payload.title)return toast('Enter an announcement title.');
 try{
  const currentPage=document.querySelector('.page.active')?.id?.replace('page-','')||'batch-community';
  const editingId=window.batchAnnouncementEditingId;
  if(editingId)await window.CampusSphereAuth.updateBatchAnnouncement(data.activeBatch.id,editingId,payload);
  else await window.CampusSphereAuth.createBatchAnnouncement(data.activeBatch.id,payload);
  await refreshLiveBatchData(data.activeBatch.id);
  window.batchAnnouncementEditingId=null;
  closeModal();renderPage(currentPage);
  toast(editingId?'Announcement updated.':'Batch announcement published.');
 }catch(err){toast(err.message)}
};
window.cancelBatchAnnouncement=async function(announcementId){
 if(!data.activeBatch||!canManageBatch())return toast('You are not authorized to manage announcements in this batch.');
 const item=(data.batchAnnouncements||[]).find(a=>String(a.id)===String(announcementId));
 if(!item)return toast('Announcement not found. Refresh the batch and try again.');
 if(!confirm('Cancel "'+item.title+'"? It will remain visible as cancelled, but will no longer appear as an upcoming calendar event.'))return;
 try{
  const currentPage=document.querySelector('.page.active')?.id?.replace('page-','')||'batch-community';
  await window.CampusSphereAuth.cancelBatchAnnouncement(data.activeBatch.id,announcementId);
  await refreshLiveBatchData(data.activeBatch.id);
  renderPage(currentPage);
  toast('Announcement cancelled.');
 }catch(err){toast(err.message)}
};
function showLiveBatchStaffModal(){
 if(!canAssignBatchRoles())return toast('Only a platform or department administrator can appoint CR/ACR roles.');
 if(!data.activeBatch)return toast('Select a batch community first.');
 const members=data.batchMembers||[];
 const currentCr=members.find(m=>m.membershipRole==='CR')?.userId||'';
 const acrs=members.filter(m=>m.membershipRole==='ACR').map(m=>m.userId);
 modal(`<div class="modal-head"><h2>Manage batch CR / ACR</h2><button class="close-btn" onclick="closeModal()">×</button></div>
 <p class="muted small">Appointments are stored against this batch. Only authorized platform or matching department administrators can change them.</p>
 <div class="field"><label>Course Representative (one active CR)</label><select id="batchCrSelect"><option value="">No CR appointed</option>${members.map(m=>`<option value="${esc(m.userId)}" ${m.userId===currentCr?'selected':''}>${esc(m.fullName)} · ${esc(m.studentId||'Student')}</option>`).join('')}</select></div>
 <div class="field" style="margin-top:14px"><label>Assistant Course Representatives</label><div class="staff-picker">${members.filter(m=>m.userId!==currentCr).map(m=>`<label><input type="checkbox" class="live-batch-acr" value="${esc(m.userId)}" ${acrs.includes(m.userId)?'checked':''}> ${esc(m.fullName)} <span class="muted small">(${esc(m.studentId||'Student')})</span></label>`).join('')}</div></div>
 <div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="saveLiveBatchStaff()">Save appointments</button></div>`);
}
window.saveLiveBatchStaff=async function(){
 if(!canAssignBatchRoles()||!data.activeBatch)return toast('You are not authorized to change batch appointments.');
 const batchId=data.activeBatch.id;
 const crId=getVal('batchCrSelect');
 const acrIds=[...document.querySelectorAll('.live-batch-acr:checked')].map(x=>x.value).filter(id=>id!==crId);
 try{
  const members=data.batchMembers||[];
  // Remove old CR/ACR appointments first so the single-CR database constraint is respected.
  for(const member of members){
   const nextRole=member.userId===crId?'CR':acrIds.includes(member.userId)?'ACR':'STUDENT';
   if(member.membershipRole!==nextRole&&member.membershipRole!=='STUDENT'&&nextRole!=='CR'){
    await window.CampusSphereAuth.updateBatchMemberRole(batchId,member.userId,'STUDENT');
   }
  }
  if(crId)await window.CampusSphereAuth.updateBatchMemberRole(batchId,crId,'CR');
  for(const id of acrIds){
   const current=members.find(m=>m.userId===id);
   if(!current||current.membershipRole!=='ACR')await window.CampusSphereAuth.updateBatchMemberRole(batchId,id,'ACR');
  }
  await refreshLiveBatchData(batchId);closeModal();renderPage('batch-community');toast('CR/ACR appointments saved for this batch.');
 }catch(err){toast(err.message)}
};
function showBatchStaffModal(){
 if(window.CampusSphereAuth?.isLive())return showLiveBatchStaffModal();
 return showDemoBatchStaffModal();
}
function renderFeed(){
 if(window.CampusSphereAuth?.isLive()&&data.batchDataLoaded){
  const items=[...(data.batchAnnouncements||[])].sort((a,b)=>String(b.createdAt||'').localeCompare(String(a.createdAt||'')));
  const rows=items.map(function(a){
   const date=a.eventDate||((a.createdAt||'').slice(0,10))||'Recently';
   const details=a.details?'<span>'+esc(a.details)+'</span>':'';
   return '<div class="announcement-row"><div class="bullet-icon">⚑</div><div class="row-main"><strong>'+esc(a.title)+'</strong><span>'+esc(a.announcementType)+' · '+esc(a.topic||'General update')+' · '+esc(date)+'</span>'+details+'</div><span class="tag '+(String(a.status).toUpperCase()==='CANCELLED'?'red':'')+'">'+esc(a.status)+'</span>'+batchAnnouncementActions(a)+'</div>';
  }).join('');
  return heading('Batch Community Feed',data.activeBatch?'Official updates from '+data.activeBatch.name+'.':'Join a batch community to see its official updates.')+'<div class="panel"><div class="tabs"><span class="tag green">Live batch updates</span></div>'+(rows||'<div class="empty-state">No announcements have been published to this batch yet.</div>')+'</div>';
 }
 return heading('University Feed','Important updates from your courses and department.')+'<div class="panel"><div class="tabs"><button class="tab active">All updates</button><button class="tab">My courses</button><button class="tab">Exams & CTs</button><button class="tab">Assignments</button><button class="tab">Department</button></div>'+announcementRows(30)+'</div>';
}

function renderLibrary(filter=''){
 if(window.CampusSphereAuth?.isLive()){
  return heading('Materials Library','Live shared files are organized within each batch community.')
   +'<div class="panel empty-state" style="padding:28px;text-align:center"><h3>Open your batch course library</h3><p class="muted small">Choose a batch to browse its verified course list, shared files and Save to My Notes actions.</p><button class="btn btn-primary" data-page="batch-community">Open Batch Community</button></div>';
 }
 const cf=data.selectedLibraryCourse||'all';const list=data.materials.filter(m=>(!filter||`${m.title} ${m.course} ${m.category}`.toLowerCase().includes(filter.toLowerCase()))&&(cf==='all'||m.course===cf));const uploadAction=canManageBatch()&&!window.CampusSphereAuth?.isLive()?`<button class="btn btn-primary" data-action="upload-material">↑ Upload Material</button>`:'';return `${heading('Department & Course Materials','Browse semester resources organized separately by course.',uploadAction)}<div class="panel"><div class="panel-head library-filters"><input class="control" style="max-width:360px" id="materialSearch" placeholder="Search title, course or category..." value="${esc(filter)}"><select class="control" id="libraryCourseFilter" style="max-width:260px"><option value="all" ${cf==='all'?'selected':''}>All courses</option>${data.courses.map(c=>`<option value="${esc(c.code)}" ${cf===c.code?'selected':''}>${esc(c.code)} · ${esc(c.name)}</option>`).join('')}</select><span class="tag">${list.length} resources</span></div>${list.map(m=>`<div class="material-row"><div class="bullet-icon">▤</div><div class="row-main"><strong>${esc(m.title)}</strong><span>${esc(m.course)} · ${esc(m.category)} · ${esc(m.size)} · ${esc(m.uploader)}</span></div><span class="tag">${esc(m.format)}</span>${isMaterialSaved(m.id)?'<span class="tag green">✓ Saved</span>':`<button class="btn btn-light" data-action="save-material" data-id="${m.id}">＋ Save to My Notes</button>`}<button class="action-link" data-action="material-view" data-id="${m.id}">Details</button></div>`).join('')||'<div class="empty-state">No matching materials found.</div>'}</div><div class="notice-box" style="margin-top:12px">Shared material access follows its course and department permissions. Saving a resource adds a personal reference; it does not duplicate the uploaded file.</div>`}
function renderQuestions(){return `${heading('Previous Questions','A focused collection of past class tests and examination questions.')}<div class="notice-box" style="margin-bottom:14px">This section uses the department library data. Only permitted and authorized learning resources should be shared.</div>${renderLibrary('Previous Questions').replace(/^.*?<div class="panel">/s,'<div class="panel">')}`}
function typeOptions(){return ['Class','Class Test','Midterm Exam','Final Exam','Assignment','Lab','Project','General Announcement']}
function dynamicFields(type){let f='';const field=(id,label,placeholder='',kind='text',hint='')=>`<div class="field"><label>${label}</label><input id="${id}" type="${kind}" placeholder="${placeholder}" ${kind==='date'?'value="2026-12-15"':id==='start'?'value="10:00"':id==='end'?'value="11:00"':''}></div>`;const area=(id,label,placeholder)=>`<div class="field full"><label>${label}</label><textarea id="${id}" placeholder="${placeholder}"></textarea></div>`;
 if(type==='Class'){f+=field('number','Class / session label','e.g. Class 1');f+=field('topic','Topic','Class topic');f+=field('date','Date','','date');f+=field('start','Start time','','time');f+=field('end','End time','','time');f+=field('room','Room / location','e.g. Room 402');f+=area('details','Additional instructions','Any extra information for students...')}
 else if(type==='Class Test'){f+=`<div class="field"><label>Test number</label><select id="number"><option>CT 1</option><option>CT 2</option><option>CT 3</option><option>CT 4</option><option>CT 5</option></select></div>`+field('topic','Topic / syllabus','e.g. Linear Block Codes')+field('date','Test date','','date')+field('start','Start time','','time')+field('end','End time','','time')+`<div class="field full"><label>Syllabus / chapters</label><input id="syllabus" placeholder="e.g. Chapters 6.4.3–6.4.9"></div>`+field('room','Room / location','e.g. Room 402')+area('details','Additional instructions','Calculator, exam rules, or other instructions...')}
 else if(type==='Midterm Exam'||type==='Final Exam'){f+=field('topic','Exam coverage / subject','Syllabus or topics')+field('date','Exam date','','date')+field('start','Start time','','time')+field('end','End time','','time')+field('room','Examination room','Room / hall')+area('syllabus','Syllabus','Chapters or exam coverage')+area('details','Additional instructions','Instructions for students...')}
 else if(type==='Assignment'){f+=field('number','Assignment label','e.g. Assignment 2')+field('topic','Assignment title','Title')+field('date','Submission deadline','','date')+field('start','Deadline time','','time')+area('syllabus','Instructions / requirements','Describe the assignment and requirements...')+area('details','Additional information','Submission format, location, etc.')}
 else if(type==='Lab'){f+=field('number','Experiment number','e.g. Experiment 4')+field('topic','Experiment title','Experiment topic')+field('date','Lab date','','date')+field('start','Start time','','time')+field('end','End time','','time')+field('room','Lab room','Lab location')+field('deadline','Report deadline','','date')+area('details','Instructions','Preparation or submission instructions...')}
 else if(type==='Project'){f+=field('topic','Project title','Project name')+field('date','Submission deadline','','date')+area('syllabus','Project requirements','Describe requirements and deliverables...')+area('details','Additional instructions','Team size, submission method, etc.')}
 else{f+=field('topic','Announcement title','Enter title')+field('date','Relevant date (optional)','','date')+area('details','Announcement message','Write the announcement details...')}
 return f+`<div class="field full"><label>Attachment (optional)</label><input id="announcementFile" type="file"><span class="hint">In this preview, the file name is recorded only. Cloud upload will be connected later.</span></div>`}
function renderCR(){
 if(window.CampusSphereAuth?.isLive()){
  if(!canManageBatch())return `${heading('CR / ACR Workspace','Your active batch membership does not currently include a representative appointment.')}<div class="panel empty-state" style="padding:28px"><h3>No representative appointment</h3><p class="muted small">CR and ACR permissions are assigned per batch by an authorized administrator. Join your batch community and contact the department administrator for an appointment.</p><button class="btn btn-primary" data-page="batch-community">Open Batch Community</button></div>`;
  const role=activeBatchRole();
  const anns=data.batchAnnouncements||[];
  return `${heading(role==='ACR'?'ACR Workspace':'CR Workspace','Manage updates for '+esc(data.activeBatch?.name||'your batch'),'<button class="btn btn-primary" data-action="create-batch-announcement">＋ Publish update</button>')}<div class="cr-summary">${stat(data.batchMembers.length,'Batch members','♧')}${stat(anns.length,'Announcements','⚑','blue')}${stat(role==='CR'?1:0,'CR role','♛','green')}${stat(data.batchMembers.filter(m=>m.membershipRole==='ACR').length,'ACRs','✓','orange')}</div><div class="panel"><div class="panel-head"><h3 class="panel-title">Batch leadership</h3><button class="text-link" data-page="batch-community">Open community →</button></div>${data.batchMembers.filter(m=>['CR','ACR'].includes(m.membershipRole)).map(m=>`<div class="team-row"><span class="role-badge">${esc(m.membershipRole)}</span><strong>${esc(m.fullName)}</strong><span class="small muted">${esc(m.studentId||'Student')}</span></div>`).join('')||'<div class="empty-state">No representatives appointed.</div>'}</div><div class="panel" style="margin-top:15px"><div class="panel-head"><h3 class="panel-title">Recent batch announcements</h3><button class="text-link" data-action="create-batch-announcement">New update →</button></div>${anns.map(a=>`<div class="announcement-row"><div class="bullet-icon">⚑</div><div class="row-main"><strong>${esc(a.title)}</strong><span>${esc(a.announcementType)} · ${esc(a.eventDate||'No date')}</span></div><span class="tag">${esc(a.status)}</span></div>`).join('')||'<div class="empty-state">No announcements yet.</div>'}</div>`;
 }
 return renderDemoCR();
 function renderDemoCR(){const allowed=data.role==='cr'?data.roleAssignments.crCourses:data.role==='acr'?data.roleAssignments.acrCourses:[...data.roleAssignments.crCourses,...data.roleAssignments.acrCourses];const crCourses=data.courses.filter(c=>allowed.includes(c.code));return `${heading(data.role==='acr'?'ACR Dashboard':'CR Dashboard','Manage your authorized courses and semester resources.',`<button class="btn btn-primary" data-page="cr-announcement">＋ Create Announcement</button>`)}<div class="cr-summary">${stat(data.announcements.length,'Announcements','⚑')}${stat(data.announcements.filter(a=>a.status==='Scheduled').length,'Scheduled','▦','blue')}${stat(crCourses.reduce((s,c)=>s+c.members,0),'Course members','♧','green')}${stat(data.materials.length,'Materials','▤','orange')}</div><div class="grid two-col"><div class="panel"><div class="panel-head"><h3 class="panel-title">My assigned courses</h3><span class="role-badge">${data.role==='acr'?'✓ Verified ACR':'♛ Verified CR'} (demo)</span></div>${crCourses.map(c=>`<div class="course-row"><div class="course-code">${c.code.split('-')[1]}</div><div class="row-main"><strong>${esc(c.code)}</strong><span>${esc(c.name)} · ${c.members} members</span></div><span class="tag green">${data.role==='acr'?'ACR':'CR'}</span></div>`).join('')}</div><div class="panel"><div class="panel-head"><h3 class="panel-title">Recent announcements</h3><button class="text-link" data-page="cr-announcement">New announcement →</button></div>${announcementRows(5)}</div></div><div class="panel" style="margin-top:15px"><div class="panel-head"><div><h3 class="panel-title">Semester community team</h3><span class="small muted">${esc(data.batchCommunity.name)}</span></div><span class="tag green">Official</span></div><div class="team-row"><span class="role-badge">CR</span><strong>${esc(data.batchCommunity.cr)}</strong><span class="small muted">Community lead</span></div>${data.batchCommunity.acrs.map(n=>`<div class="team-row"><span class="tag blue">ACR</span><strong>${esc(n)}</strong><span class="small muted">Assistant CR</span></div>`).join('')}</div><div class="grid three-col" style="margin-top:15px"><div class="panel"><div class="bullet-icon">▦</div><h3 class="panel-title" style="margin:10px 0">Schedules & Exams</h3><p class="muted small">Manage course calendars and academic events.</p><button class="btn btn-light" data-page="calendar">Open calendar</button></div><div class="panel"><div class="bullet-icon">▤</div><h3 class="panel-title" style="margin:10px 0">Materials & Files</h3><p class="muted small">Share resources with enrolled students.</p><button class="btn btn-light" data-page="library">Manage materials</button></div><div class="panel"><div class="bullet-icon">♧</div><h3 class="panel-title" style="margin:10px 0">Course Members</h3><p class="muted small">View enrolled students and course activity.</p><button class="btn btn-light" data-action="view-members">View members</button></div></div>`}
}function renderCRAnnouncement(){
 if(window.CampusSphereAuth?.isLive()){
  if(!canManageBatch())return `${heading('Publish Batch Announcement','Only appointed CRs and ACRs can publish updates.')}<div class="panel empty-state" style="padding:28px">You do not have a CR/ACR appointment in the selected batch.</div>`;
  return `${heading('Publish Batch Announcement','Create a new official update for '+esc(data.activeBatch?.name||'your batch'))}<div class="panel"><div class="form-grid"><div class="field full"><label>Title</label><input id="batchAnnTitle" maxlength="180" placeholder="e.g. Class test on Linear Block Codes"></div><div class="field"><label>Type</label><select id="batchAnnType"><option>General</option><option>Class</option><option>Class Test</option><option>Exam</option><option>Assignment</option><option>Deadline</option><option>Meeting</option></select></div><div class="field"><label>Topic</label><input id="batchAnnTopic" maxlength="180"></div><div class="field"><label>Date</label><input id="batchAnnDate" type="date"></div><div class="field"><label>Start time</label><input id="batchAnnStart" type="time"></div><div class="field"><label>End time</label><input id="batchAnnEnd" type="time"></div><div class="field full"><label>Syllabus / scope</label><textarea id="batchAnnSyllabus" maxlength="4000"></textarea></div><div class="field full"><label>Details</label><textarea id="batchAnnDetails" maxlength="5000"></textarea></div></div><div class="form-actions"><button class="btn btn-primary" data-action="submit-batch-announcement">Publish announcement</button></div></div>`;
 }
 return renderDemoCRAnnouncement();
 function renderDemoCRAnnouncement(){return `${heading('Create Announcement','Choose a course and event type. CampusSphere formats the notice and updates the course workspace.',`<span class="role-badge">${data.role==='acr'?'✓ ACR workspace':'♛ CR workspace'} · Demo</span>`)}<div class="cr-layout"><div class="panel"><div class="panel-head"><h3 class="panel-title">My Courses</h3><span class="tag">3 assigned</span></div>${data.courses.filter(c=>canManageCourse(c.code)).map((c,i)=>`<div class="cr-course ${c.code==='ETE-3522'?'selected':''}" data-course-pick="${c.code}"><strong style="font-size:11px">${esc(c.code)}</strong><div class="small muted">${esc(c.name)}</div><div class="small muted" style="margin-top:5px">${c.members} students · CR</div></div>`).join('')}<div class="notice-box" style="margin-top:12px">Only courses assigned to your CR/ACR role appear here. This prototype uses sample permissions.</div></div><div class="panel"><div class="panel-head"><h3 class="panel-title">✦ Create Announcement</h3><span class="tag green">Auto-format ON</span></div><form id="announcementForm"><div class="step-block"><div class="step-label"><span class="step-num">1</span>Select course</div><div class="field"><select id="announceCourse">${data.courses.filter(c=>canManageCourse(c.code)).map(c=>`<option value="${c.code}" ${c.code==='ETE-3522'?'selected':''}>${c.code} — ${esc(c.name)}</option>`).join('')}</select></div></div><div class="step-block"><div class="step-label"><span class="step-num">2</span>Announcement type</div><div class="choice-row" id="typeChoices">${typeOptions().map((t,i)=>`<button type="button" class="choice ${i===1?'selected':''}" data-type="${t}">${t}</button>`).join('')}</div><input type="hidden" id="announceType" value="Class Test"></div><div class="step-block"><div class="step-label"><span class="step-num">3</span>Event information</div><div class="form-grid" id="dynamicFields">${dynamicFields('Class Test')}</div></div><div class="step-block"><div class="step-label"><span class="step-num">4</span>Announcement preview</div><div class="preview-card" id="announcePreview"><span class="tag red">ETE-3522 · CLASS TEST</span><h3>CT 1 – Linear Block Codes</h3><div class="preview-detail">▦ December 15, 2026</div><div class="preview-detail">◷ 10:00 – 11:00</div><div class="preview-detail">▤ Syllabus: Chapters 6.4.3–6.4.9</div><p class="small muted">The preview updates as you fill in the form.</p></div></div><div class="form-actions"><button type="button" class="btn btn-outline" data-action="reset-announcement">Reset</button><button type="button" class="btn btn-light" data-action="preview-announcement">↗ Preview</button><button type="submit" class="btn btn-primary">➤ Publish Announcement</button></div></form></div><div class="cr-side-right"><div class="panel"><h3 class="panel-title">Automatic actions</h3><div class="task-row"><span class="tag green">✓</span><div class="row-main"><strong>Generate formatted title</strong><span>Based on course and type</span></div></div><div class="task-row"><span class="tag green">✓</span><div class="row-main"><strong>Add to course calendar</strong><span>When the event has a date</span></div></div><div class="task-row"><span class="tag green">✓</span><div class="row-main"><strong>Update University Feed</strong><span>For enrolled students</span></div></div><div class="task-row"><span class="tag green">✓</span><div class="row-main"><strong>Create notifications</strong><span>In-app notification records</span></div></div><div class="task-row"><span class="tag orange">Later</span><div class="row-main"><strong>Telegram delivery</strong><span>After bot connection</span></div></div></div><div class="panel"><h3 class="panel-title">Announcement tips</h3><p class="muted small" style="line-height:1.7">Select the right event type. Required fields will appear automatically. Review the generated announcement before publishing. Editing or cancelling an event should update its existing calendar entry.</p></div></div></div>`}
}function renderAdmin(){
 if(window.CampusSphereAuth?.isLive()){
  const batches=data.batchCommunities||[];const b=data.activeBatch;
  const roleName=String(data.profile?.role||data.role||'').toUpperCase();
  const isBatchAdministrator=['ADMIN','PLATFORM_ADMIN','DEPARTMENT_ADMIN'].includes(roleName);
  const adminActions=b&&isBatchAdministrator
   ? '<button class="btn btn-light" data-action="batch-audit-log">View audit log</button><button class="btn btn-primary" data-action="manage-batch-staff">Manage CR / ACR</button>'
   : '';
  return heading('Administration','Administrative actions are scoped to the batches your account is authorized to manage.',adminActions)+
   '<div class="grid stats-grid">'+stat(batches.length,'Accessible batches','♧')+stat(b?.memberCount||0,'Active batch members','♧','blue')+stat((data.batchMembers||[]).filter(m=>m.membershipRole==='CR').length,'CR appointed','♛','green')+stat((data.batchMembers||[]).filter(m=>m.membershipRole==='ACR').length,'ACRs appointed','✓','orange')+'</div>'+
   '<div class="grid two-col"><div class="panel"><div class="panel-head"><h3 class="panel-title">Accessible communities</h3><span class="tag">'+batches.length+'</span></div>'+(batches.map(x=>'<div class="course-row"><div class="bullet-icon">♧</div><div class="row-main"><strong>'+esc(x.name)+'</strong><span>'+esc(x.department)+' · '+esc(x.semester)+' · '+x.memberCount+' active members</span></div><span class="tag">'+esc(x.membershipRole)+'</span></div>').join('')||'<div class="empty-state">No communities are available to this administrator account.</div>')+'</div>'+
   '<div class="panel"><h3 class="panel-title">Current batch management</h3>'+(b?'<p class="muted small">'+esc(b.name)+' · '+esc(b.department)+' · '+esc(b.semester)+'</p><p class="muted small">CR and ACR appointments are stored per batch. The backend checks the administrator role and department match.</p><button class="btn btn-primary" data-action="manage-batch-staff">Manage appointments</button>':'<div class="empty-state">Join or select a batch community to manage its appointments.</div>')+'</div></div>';
 }
 return heading('Administration','Platform overview and management tools.')+'<div class="grid stats-grid">'+stat('128','Demo students','♧')+stat('4','Departments','▤','blue')+stat(data.courses.length,'Courses','▱','green')+stat('3.8 GB','Illustrative storage','☁','orange')+'</div><div class="grid two-col"><div class="panel"><h3 class="panel-title">Management areas</h3>'+['Universities & Departments','Courses & Enrollments','CR Assignments','Student Verification','Materials Moderation','Storage & Audit Logs'].map(x=>'<div class="course-row"><div class="bullet-icon">⚙</div><div class="row-main"><strong>'+x+'</strong><span>Management section preview</span></div><span class="tag">Planned</span></div>').join('')+'</div><div class="panel"><h3 class="panel-title">Important</h3><div class="notice-box">Administrative features require a verified administrator account and server-side authorization.</div></div></div>';
}

async function openBatchAuditLog(batchId){
 try{
  const entries=await window.CampusSphereAuth.listBatchAuditLog(batchId,50);
  const rows=(Array.isArray(entries)?entries:[]).map(entry=>{
   const date=entry.createdAt?new Date(entry.createdAt).toLocaleString():'';
   const metadata=entry.metadata?'<details><summary>Details</summary><pre class="audit-metadata">'+esc(entry.metadata)+'</pre></details>':'';
   return '<div class="audit-entry"><div class="audit-entry-main"><strong>'+esc(entry.summary)+'</strong><span>'+esc(entry.actorName||'Unknown actor')+' · '+esc(date)+'</span><span class="small muted">'+esc(entry.action)+' · '+esc(entry.entityType)+'</span>'+metadata+'</div></div>';
  }).join('');
  modal('<div class="modal-head"><div><h2>Batch audit log</h2><span class="small muted">Recent administrative and academic changes. Maximum 50 entries.</span></div><button class="close-btn" onclick="closeModal()">×</button></div>'+
   '<div class="audit-list">'+(rows||'<div class="empty-state">No audited changes have been recorded for this batch yet.</div>')+'</div>');
 }catch(err){toast(err.message)}
}

function renderNotifications(){
 const readAllButton='<button class="btn btn-light" data-action="read-all">Mark all as read</button>';
 if(window.CampusSphereAuth?.isLive()){
  const rows=data.notifications.map(function(n){
   return '<div class="announcement-row"><div class="bullet-icon">♢</div><div class="row-main"><strong>'+esc(n.title)+'</strong><span>'+esc(n.text)+' · '+esc(n.batchName||'Batch Community')+' · '+esc(n.date)+'</span></div>'+(n.read?'<span class="tag">Read</span>':'<button class="btn btn-light" data-action="read-notification" data-id="'+esc(n.id)+'">Mark read</button>')+'</div>';
  }).join('');
  return heading('Notifications','Personal alerts from the batch communities you belong to.',readAllButton)+'<div class="panel">'+(rows||'<div class="empty-state">You are all caught up. New batch announcements will appear here.</div>')+'</div>';
 }
 const rows=data.notifications.map(n=>'<div class="announcement-row"><div class="bullet-icon">♢</div><div class="row-main"><strong>'+esc(n.title)+'</strong><span>'+esc(n.text)+' · '+esc(n.date)+'</span></div><span class="tag '+(n.read?'':'blue')+'">'+(n.read?'Read':'New')+'</span></div>').join('');
 return heading('Notifications','Important updates from your courses and department.',readAllButton)+'<div class="panel">'+(rows||'<div class="empty-state">You are all caught up.</div>')+'</div>';
}

function renderIntegrations(){return `${heading('Integrations','Connect external services to extend your CampusSphere workspace.')}<div class="grid two-col"><div class="panel"><div class="integration-card"><div class="integration-logo" style="color:#4285f4">▲</div><div class="row-main"><strong>Google Drive</strong><span>Link files, attach documents and access permitted Drive resources.</span></div><span class="tag orange">Not connected</span></div><p class="muted small" style="line-height:1.7">Google OAuth must be configured in the backend. The connection must use minimal permissions and keep tokens server-side.</p><button class="btn btn-primary" data-action="integration-info" data-name="Google Drive">Configure Google Drive</button></div><div class="panel"><div class="integration-card"><div class="integration-logo" style="color:#229ed9">➤</div><div class="row-main"><strong>Telegram Bot</strong><span>Receive course announcements and academic reminders.</span></div><span class="tag orange">Not connected</span></div><p class="muted small" style="line-height:1.7">A Telegram bot token and secure account-linking flow are required. The token must never be placed in browser code.</p><button class="btn btn-primary" data-action="integration-info" data-name="Telegram">Configure Telegram</button></div></div>`}
function renderSettings(){
 if(window.CampusSphereAuth?.isLive()){
  return heading('Settings','Manage your CampusSphere preferences.')+'<div class="panel"><div class="settings-row"><div><strong>Appearance</strong><div class="small muted">Switch between light and dark mode.</div></div><button class="btn btn-light" id="settingsTheme">Toggle theme</button></div><div class="settings-row"><div><strong>Data mode</strong><div class="small muted">Notes, tasks, batch membership, notifications and saved material references are stored in your account.</div></div><span class="tag green">Live account</span></div><div class="settings-row"><div><strong>Batch community</strong><div class="small muted">'+esc(data.activeBatch?.name||'No batch joined')+' · '+esc(data.activeBatch?.membershipRole||'STUDENT')+'</div></div><button class="btn btn-light" data-page="batch-community">Open</button></div><div class="settings-row"><div><strong>Privacy</strong><div class="small muted">Shared files use private batch storage. Personal notes and notifications are restricted to your account.</div></div><span class="tag green">Protected workspace</span></div></div>';
 }
 return heading('Settings','Manage your CampusSphere preferences.')+'<div class="panel"><div class="settings-row"><div><strong>Appearance</strong><div class="small muted">Switch between light and dark mode.</div></div><button class="btn btn-light" id="settingsTheme">Toggle theme</button></div><div class="settings-row"><div><strong>Demo data</strong><div class="small muted">Reset notes, tasks and announcements to the original sample state.</div></div><button class="btn btn-outline" data-action="reset-demo">Reset demo</button></div><div class="settings-row"><div><strong>Data mode</strong><div class="small muted">This preview saves records in this browser and uploaded sample files in IndexedDB.</div></div><span class="tag orange">Local demo</span></div><div class="settings-row"><div><strong>Privacy</strong><div class="small muted">Do not enter real passwords or private student information in this preview.</div></div><span class="tag green">Demo safe-use</span></div></div>';
}


function academicCanManage(){
 const role=String(data.profile?.role||'').toUpperCase();
 return role==='PLATFORM_ADMIN'||role==='DEPARTMENT_ADMIN';
}
function academicIsPlatformAdmin(){
 return String(data.profile?.role||'').toUpperCase()==='PLATFORM_ADMIN';
}
function academicDepartmentName(id){
 const item=(data.academicCatalog?.departments||[]).find(x=>String(x.id)===String(id));
 return item?item.name+' ('+item.code+')':'Selected department';
}
function renderAcademicCatalogue(){
 const a=data.academicCatalog||{universities:[],departments:[],programs:[],terms:[],courses:[],offerings:[],enrollments:[]};
 if(a.loadError){
  return heading('Academic Catalogue','The catalogue service is not available in the current backend release.')
   +'<div class="panel"><div class="notice-box">The academic catalogue backend has not finished activating. Your existing batch community, notes, announcements and course materials remain available. This page will load the official university catalogue as soon as its database and API release is active.</div><div class="form-actions"><button class="btn btn-primary" data-action="refresh-academic-catalogue">Retry catalogue connection</button><button class="btn btn-light" data-page="batch-community">Open Batch Community</button></div></div>';
 }
 if(!window.CampusSphereAuth?.isLive()){
  return heading('Academic Catalogue','The institutional catalogue is available after signing in to a live CampusSphere account.')
   +'<div class="panel"><div class="notice-box">This section uses verified university, department, term and course records. Demo-only sample courses are not inserted into the official catalogue.</div></div>';
 }
 const canManage=academicCanManage(), platform=academicIsPlatformAdmin();
 const currentDept=a.departments.find(d=>String(d.id)===String(a.departmentId));
 const universityRows=(a.universities||[]).map(u=>'<div class="course-row"><div class="bullet-icon">▦</div><div class="row-main"><strong>'+esc(u.name)+'</strong><span>'+esc(u.slug)+' · '+esc(u.countryCode||'')+'</span></div><span class="tag">'+(u.isActive?'Active':'Inactive')+'</span></div>').join('');
 const departmentRows=(a.departments||[]).map(d=>'<div class="course-row"><div class="bullet-icon">▤</div><div class="row-main"><strong>'+esc(d.name)+'</strong><span>'+esc(d.code)+' · '+esc(d.universityName||'University')+'</span></div><span class="tag">'+(d.isActive?'Active':'Inactive')+'</span></div>').join('');
 const deptOptions=(a.departments||[]).map(d=>'<option value="'+esc(d.id)+'" '+(String(d.id)===String(a.departmentId)?'selected':'')+'>'+esc(d.name)+' · '+esc(d.code)+'</option>').join('');
 const termOptions=(a.terms||[]).map(t=>'<option value="'+esc(t.id)+'" '+(String(t.id)===String(a.termId)?'selected':'')+'>'+esc(t.termName)+' · '+esc(t.academicYear)+'</option>').join('');
 const programRows=(a.programs||[]).map(x=>'<div class="course-row"><div class="bullet-icon">▱</div><div class="row-main"><strong>'+esc(x.name)+'</strong><span>'+esc(x.code)+' · '+esc(x.degreeLevel)+' · '+esc(x.durationSemesters||'')+' semesters</span></div></div>').join('');
 const termRows=(a.terms||[]).map(x=>'<div class="course-row"><div class="bullet-icon">▦</div><div class="row-main"><strong>'+esc(x.termName)+' · '+esc(x.academicYear)+'</strong><span>'+esc(x.status)+' · '+esc(x.startsOn||'Date not set')+' to '+esc(x.endsOn||'Date not set')+'</span></div></div>').join('');
 const courseRows=(a.courses||[]).map(x=>'<div class="course-row"><div class="course-code">'+esc(String(x.code||'').slice(-4))+'</div><div class="row-main"><strong>'+esc(x.code)+' · '+esc(x.title)+'</strong><span>'+esc(x.credits)+' credits</span></div></div>').join('');
 const enrollments=(a.enrollments||[]).map(x=>'<div class="course-row"><div class="bullet-icon">✓</div><div class="row-main"><strong>'+esc(x.courseCode)+' · '+esc(x.courseTitle)+'</strong><span>'+esc(x.termName)+' · '+esc(x.academicYear)+' · Section '+esc(x.sectionCode)+'</span></div><span class="tag green">Enrolled</span><button class="action-link" data-action="drop-academic-enrollment" data-id="'+esc(x.courseOfferingId)+'">Drop</button></div>').join('');
 const offers=(a.offerings||[]).map(x=>{
  const enrolled=(a.enrollments||[]).some(e=>String(e.courseOfferingId)===String(x.id));
  const matchingBatch=data.activeBatch&&data.activeBatch.official&&String(data.activeBatch.academicTermId)===String(x.academicTermId);
  const action=matchingBatch?(enrolled?'<span class="tag green">Enrolled</span>':'<button class="btn btn-primary" data-action="enroll-academic-offering" data-id="'+esc(x.id)+'">Enroll</button>'):'';
  return '<div class="course-row"><div class="bullet-icon">▱</div><div class="row-main"><strong>'+esc(x.courseCode)+' · '+esc(x.courseTitle)+'</strong><span>Section '+esc(x.sectionCode)+' · '+esc(x.instructorName||'Instructor not set')+' · '+esc(x.capacity||'No capacity limit')+'</span></div>'+action+'</div>';
 }).join('');
 const adminRows=(a.departmentAdmins||[]).map(x=>'<div class="course-row"><div class="avatar">'+initials(x.fullName)+'</div><div class="row-main"><strong>'+esc(x.fullName)+'</strong><span>'+esc(x.email)+'</span></div><button class="action-link" data-action="revoke-department-admin" data-id="'+esc(x.userId)+'">Revoke</button></div>').join('');
 const platformActions=platform?'<button class="btn btn-outline" data-action="add-academic-university">＋ Add university</button><button class="btn btn-outline" data-action="add-academic-department">＋ Add department</button>':'';
 const deptActions=canManage?'<button class="btn btn-outline" data-action="add-academic-program">＋ Add program</button><button class="btn btn-outline" data-action="add-academic-term">＋ Add term</button><button class="btn btn-outline" data-action="add-academic-course">＋ Add course</button><button class="btn btn-outline" data-action="add-academic-offering">＋ Add course offering</button><button class="btn btn-primary" data-action="create-official-community">＋ Create official batch</button>':'';
 const adminBox=platform&&currentDept?'<div class="panel"><div class="panel-head"><h3 class="panel-title">Department administrators</h3><button class="btn btn-light" data-action="assign-department-admin">＋ Assign administrator</button></div>'+(adminRows||'<div class="empty-state">No department administrators assigned.</div>')+'</div>':'';
 return heading('Academic Catalogue','Official university structure, academic terms, course offerings and student enrollment.','<button class="btn btn-light" data-action="refresh-academic-catalogue">Refresh</button>')
  +'<div class="grid stats-grid">'+stat((a.universities||[]).length,'Universities','▦')+stat((a.departments||[]).length,'Departments','▤','blue')+stat((a.courses||[]).length,'Courses in selected department','▱','green')+stat((a.enrollments||[]).length,'My active enrollments','✓','orange')+'</div>'
  +'<div class="grid two-col"><div class="panel"><div class="panel-head"><h3 class="panel-title">Universities</h3><span class="tag">'+(a.universities||[]).length+'</span></div>'+(universityRows||'<div class="empty-state">No university records have been configured yet.</div>')+'</div>'
  +'<div class="panel"><div class="panel-head"><h3 class="panel-title">Departments</h3><span class="tag">'+(a.departments||[]).length+'</span></div>'+(departmentRows||'<div class="empty-state">No department records have been configured yet.</div>')+'</div></div>'
  +'<div class="panel" style="margin-top:15px"><div class="panel-head"><h3 class="panel-title">Department workspace</h3><span class="small muted">'+(currentDept?esc(currentDept.universityName||''): 'Select a department')+'</span></div>'
  +(deptOptions?'<div class="field" style="max-width:480px"><label>Department</label><select id="academicDepartmentSelect">'+deptOptions+'</select></div>':'<div class="empty-state">The catalogue has no departments yet. An authorised platform administrator can create the university and department structure.</div>')
  +(currentDept?'<div class="toolbar" style="margin-top:12px;display:flex;gap:8px;flex-wrap:wrap">'+platformActions+deptActions+'</div>':'')+'</div>'
  +(currentDept?'<div class="grid two-col" style="margin-top:15px"><div class="panel"><h3 class="panel-title">Programs</h3>'+(programRows||'<div class="empty-state">No programs configured.</div>')+'</div><div class="panel"><h3 class="panel-title">Academic terms</h3>'+(termRows||'<div class="empty-state">No academic terms configured.</div>')+'</div></div>':'')
  +(currentDept?'<div class="grid two-col" style="margin-top:15px"><div class="panel"><h3 class="panel-title">Catalogue courses</h3>'+(courseRows||'<div class="empty-state">No courses configured.</div>')+'</div><div class="panel"><h3 class="panel-title">Course offerings</h3>'+(termOptions?'<div class="field"><label>Academic term</label><select id="academicTermSelect">'+termOptions+'</select></div>':'')+(offers||'<div class="empty-state">No offerings for this term.</div>')+'</div></div>':'')
  +(currentDept?adminBox:'')
  +'<div class="panel" style="margin-top:15px"><div class="panel-head"><h3 class="panel-title">My course enrollments</h3><span class="tag">'+(a.enrollments||[]).length+'</span></div>'+(enrollments||'<div class="empty-state">You have no active catalogue enrollments.</div>')+'</div>';
}
async function loadAcademicCatalogue(departmentId,termId){
 const a=data.academicCatalog||(data.academicCatalog={universities:[],departments:[],programs:[],terms:[],courses:[],offerings:[],enrollments:[],departmentId:null,termId:null,loaded:false});
 a.loadError=null;
 try{
  const [universities,departments,enrollments]=await Promise.all([
   window.CampusSphereAuth.listAcademicUniversities(),
   window.CampusSphereAuth.listAcademicDepartments(),
   window.CampusSphereAuth.listMyAcademicEnrollments()
  ]);
  a.universities=Array.isArray(universities)?universities:[];
  a.departments=Array.isArray(departments)?departments:[];
  a.enrollments=Array.isArray(enrollments)?enrollments:[];
  const selected=a.departments.find(d=>String(d.id)===String(departmentId||a.departmentId))||a.departments[0]||null;
  a.departmentId=selected?selected.id:null;
  a.programs=[];a.terms=[];a.courses=[];a.offerings=[];a.departmentAdmins=[];
  if(selected){
   const [programs,terms,courses]=await Promise.all([
    window.CampusSphereAuth.listAcademicPrograms(selected.id),
    window.CampusSphereAuth.listAcademicTerms(selected.id),
    window.CampusSphereAuth.listAcademicCourses(selected.id)
   ]);
   a.programs=Array.isArray(programs)?programs:[];
   a.terms=Array.isArray(terms)?terms:[];
   a.courses=Array.isArray(courses)?courses:[];
   const term=a.terms.find(t=>String(t.id)===String(termId||a.termId))||a.terms[0]||null;
   a.termId=term?term.id:null;
   if(term){
    const offerings=await window.CampusSphereAuth.listAcademicOfferings(term.id);
    a.offerings=Array.isArray(offerings)?offerings:[];
   }
   if(academicIsPlatformAdmin()){
    const admins=await window.CampusSphereAuth.listDepartmentAdministrators(selected.id);
    a.departmentAdmins=Array.isArray(admins)?admins:[];
   }
  }else{a.termId=null}
  a.loaded=true;
  const page=document.getElementById('page-academic-catalogue');
  if(page&&page.classList.contains('active'))page.innerHTML=renderAcademicCatalogue();
  updateRoleUI();
 }catch(err){
  a.loaded=true;
  a.loadError=err.message||'Service unavailable';
  const page=document.getElementById('page-academic-catalogue');
  if(page&&page.classList.contains('active'))page.innerHTML=renderAcademicCatalogue();
 }
}
function showAcademicUniversityModal(){
 modal('<div class="modal-head"><h2>Add university</h2><button class="close-btn" onclick="closeModal()">×</button></div><div class="form-grid"><div class="field full"><label>University name</label><input id="academicName" maxlength="180" placeholder="Official university name"></div><div class="field"><label>URL slug</label><input id="academicSlug" maxlength="90" placeholder="university-name"></div><div class="field"><label>Country code</label><input id="academicCountry" maxlength="2" value="BD"></div></div><div class="form-actions"><button class="btn btn-primary" data-action="academic-save-university">Save university</button></div>');
}
function showAcademicDepartmentModal(){
 const a=data.academicCatalog;
 if(!a.universities.length)return toast('Add a university first.');
 modal('<div class="modal-head"><h2>Add department</h2><button class="close-btn" onclick="closeModal()">×</button></div><div class="form-grid"><div class="field full"><label>University</label><select id="academicUniversityId">'+a.universities.map(u=>'<option value="'+esc(u.id)+'">'+esc(u.name)+'</option>').join('')+'</select></div><div class="field"><label>Department code</label><input id="academicCode" maxlength="30" placeholder="ETE"></div><div class="field"><label>Department name</label><input id="academicTitle" maxlength="180" placeholder="Electronic and Telecommunication Engineering"></div><div class="field full"><label>Description</label><textarea id="academicDescription"></textarea></div></div><div class="form-actions"><button class="btn btn-primary" data-action="academic-save-department">Save department</button></div>');
}
function showAcademicProgramModal(){
 const a=data.academicCatalog;
 modal('<div class="modal-head"><h2>Add academic program</h2><button class="close-btn" onclick="closeModal()">×</button></div><div class="form-grid"><div class="field"><label>Program code</label><input id="academicCode" maxlength="40" placeholder="BSc-ETE"></div><div class="field"><label>Program name</label><input id="academicTitle" maxlength="180" placeholder="B.Sc. in ETE"></div><div class="field"><label>Degree level</label><select id="academicDegree"><option>UNDERGRADUATE</option><option>POSTGRADUATE</option><option>DIPLOMA</option><option>DOCTORAL</option><option>OTHER</option></select></div><div class="field"><label>Duration (semesters)</label><input id="academicDuration" type="number" min="1" max="24" value="8"></div></div><div class="form-actions"><button class="btn btn-primary" data-action="academic-save-program">Save program</button></div>');
}
function showAcademicTermModal(){
 const a=data.academicCatalog;
 modal('<div class="modal-head"><h2>Add academic term</h2><button class="close-btn" onclick="closeModal()">×</button></div><div class="form-grid"><div class="field"><label>Program</label><select id="academicProgramId"><option value="">No program link</option>'+a.programs.map(x=>'<option value="'+esc(x.id)+'">'+esc(x.name)+'</option>').join('')+'</select></div><div class="field"><label>Academic year</label><input id="academicYear" maxlength="20" placeholder="2026-2027"></div><div class="field"><label>Term name</label><input id="academicTermName" maxlength="80" placeholder="5th Semester"></div><div class="field"><label>Semester number</label><input id="academicSemesterNumber" type="number" min="1" max="16"></div><div class="field"><label>Start date</label><input id="academicStartsOn" type="date"></div><div class="field"><label>End date</label><input id="academicEndsOn" type="date"></div><div class="field"><label>Status</label><select id="academicTermStatus"><option>PLANNED</option><option>ACTIVE</option><option>COMPLETED</option><option>CANCELLED</option></select></div></div><div class="form-actions"><button class="btn btn-primary" data-action="academic-save-term">Save term</button></div>');
}
function showAcademicCourseModal(){
 modal('<div class="modal-head"><h2>Add catalogue course</h2><button class="close-btn" onclick="closeModal()">×</button></div><div class="form-grid"><div class="field"><label>Course code</label><input id="academicCode" maxlength="40" placeholder="ETE-3521"></div><div class="field"><label>Course title</label><input id="academicTitle" maxlength="180"></div><div class="field"><label>Credits</label><input id="academicCredits" type="number" min="0" max="30" step="0.5" value="3"></div><div class="field full"><label>Description</label><textarea id="academicDescription"></textarea></div></div><div class="form-actions"><button class="btn btn-primary" data-action="academic-save-course">Save course</button></div>');
}
function showAcademicOfferingModal(){
 const a=data.academicCatalog;
 if(!a.terms.length||!a.courses.length)return toast('Create at least one academic term and one course first.');
 modal('<div class="modal-head"><h2>Create course offering</h2><button class="close-btn" onclick="closeModal()">×</button></div><div class="form-grid"><div class="field full"><label>Academic term</label><select id="academicOfferingTerm">'+a.terms.map(x=>'<option value="'+esc(x.id)+'">'+esc(x.termName)+' · '+esc(x.academicYear)+'</option>').join('')+'</select></div><div class="field full"><label>Course</label><select id="academicOfferingCourse">'+a.courses.map(x=>'<option value="'+esc(x.id)+'">'+esc(x.code)+' · '+esc(x.title)+'</option>').join('')+'</select></div><div class="field"><label>Section</label><input id="academicSection" maxlength="30" value="A"></div><div class="field"><label>Instructor</label><input id="academicInstructor" maxlength="160"></div><div class="field"><label>Capacity (optional)</label><input id="academicCapacity" type="number" min="1" max="1000"></div></div><div class="form-actions"><button class="btn btn-primary" data-action="academic-save-offering">Save offering</button></div>');
}
function showOfficialCommunityModal(){
 const a=data.academicCatalog;
 if(!a.termId)return toast('Create or select an academic term first.');
 modal('<div class="modal-head"><h2>Create official batch community</h2><button class="close-btn" onclick="closeModal()">×</button></div><p class="muted small">This creates one official batch community linked to the selected term. Students can join using the generated invite code.</p><div class="form-grid"><div class="field full"><label>Community name</label><input id="academicCommunityName" maxlength="160" placeholder="'+esc(academicDepartmentName(a.departmentId)+' · '+(a.terms.find(t=>String(t.id)===String(a.termId))?.termName||'Semester'))+'"></div><div class="field full"><label>Description</label><textarea id="academicCommunityDescription"></textarea></div></div><div class="form-actions"><button class="btn btn-primary" data-action="academic-save-official-community">Create official community</button></div>');
}
function showDepartmentAdminModal(){
 modal('<div class="modal-head"><h2>Assign department administrator</h2><button class="close-btn" onclick="closeModal()">×</button></div><p class="muted small">Enter the UUID of an existing verified student account. Only platform administrators can make this assignment.</p><div class="field"><label>Account user ID</label><input id="academicAdminUserId" maxlength="36" placeholder="UUID"></div><div class="form-actions"><button class="btn btn-primary" data-action="academic-save-department-admin">Assign administrator</button></div>');
}
function renderPage(page){
 const map={dashboard:renderDashboard,profile:renderProfile,notes:renderNotes,tasks:renderTasks,calendar:renderCalendar,files:renderFiles,courses:renderCourses,groups:renderGroups,'batch-community':renderBatchCommunity,feed:renderFeed,library:()=>renderLibrary(),questions:renderQuestions,cr:renderCR,'cr-announcement':renderCRAnnouncement,admin:renderAdmin,'academic-catalogue':renderAcademicCatalogue,notifications:renderNotifications,integrations:renderIntegrations,settings:renderSettings};
 const fn=map[page];if(fn)document.getElementById(`page-${page}`).innerHTML=fn();
 updateRoleUI();
 if(page==='academic-catalogue'&&window.CampusSphereAuth?.isLive()&&!data.academicCatalog.loaded)loadAcademicCatalogue();
 if(page==='files'&&window.CampusSphereAuth?.isLive()&&!data.personalFilesLoaded&&!data.personalFilesLoading)loadPersonalFiles();
 if(page==='calendar'&&window.CampusSphereAuth?.isLive()&&!data.personalCalendarLoaded&&!data.personalCalendarLoading)loadPersonalCalendarEvents();
}
function updateRoleUI(){
 const batchRole=activeBatchRole();
 document.getElementById('topName').textContent=data.name;
 document.getElementById('topRole').textContent=data.role==='admin'?'Administrator':batchRole==='CR'?'Course Representative':batchRole==='ACR'?'Assistant Course Representative':'Student';
 document.getElementById('topAvatar').textContent=initials(data.name);
 document.getElementById('roleSelect').value=data.role;
 document.querySelectorAll('.cr-only').forEach(e=>e.classList.toggle('hidden',!canManageBatch()));
 document.querySelectorAll('.admin-only').forEach(e=>e.classList.toggle('hidden',data.role!=='admin'));
 document.getElementById('navNoticeCount').textContent=data.notifications.filter(n=>!n.read).length;
}
function modal(html){const d=document.getElementById('modal');document.getElementById('modalContent').innerHTML=`<div class="modal-inner">${html}</div>`;d.showModal()}
function closeModal(){document.getElementById('modal').close()}
async function saveTask(){const title=document.getElementById('newTaskTitle').value.trim();if(!title)return toast('Enter a task title.');const course=document.getElementById('newTaskCourse').value,due=document.getElementById('newTaskDue').value||null,priority=document.getElementById('newTaskPriority').value;let record={id:Date.now(),title,course,due:due||'No deadline',priority,done:false};if(window.CampusSphereAuth?.isLive()){try{const saved=await window.CampusSphereAuth.createTask({title,courseCode:course,dueDate:due,priority,done:false,description:''});record={id:saved.id,title:saved.title,course:saved.courseCode,due:saved.dueDate||'No deadline',priority:saved.priority,done:saved.done}}catch(err){return toast(err.message)}}data.tasks.unshift(record);persist();closeModal();renderPage('tasks');toast(window.CampusSphereAuth?.isLive()?'Task saved to your account.':'Task added to your demo workspace.')}
async function saveNote(id=null){const title=document.getElementById('noteTitle').value.trim();if(!title)return toast('Enter a note title.');const obj={title,course:document.getElementById('noteCourse').value,body:document.getElementById('noteBody').value,updated:'Just now'};let record={id:id||Date.now(),...obj};if(window.CampusSphereAuth?.isLive()){try{const payload={title:obj.title,courseCode:obj.course,body:obj.body};const saved=id?await window.CampusSphereAuth.updateNote(id,payload):await window.CampusSphereAuth.createNote(payload);record={id:saved.id,title:saved.title,course:saved.courseCode,body:saved.body,updated:saved.updatedAt?saved.updatedAt.slice(0,10):'Just now'}}catch(err){return toast(err.message)}}if(id){const i=data.notes.findIndex(n=>String(n.id)===String(id));if(i>=0)data.notes[i]={...data.notes[i],...record}}else data.notes.unshift(record);persist();closeModal();renderPage('notes');toast(window.CampusSphereAuth?.isLive()?'Note saved to your account.':'Note saved.') }
function showTaskModal(){modal(`<div class="modal-head"><h2>Add academic task</h2><button class="close-btn" onclick="closeModal()">×</button></div><div class="form-grid"><div class="field full"><label>Task title</label><input id="newTaskTitle" placeholder="e.g. Complete lab report"></div><div class="field"><label>Course</label><select id="newTaskCourse">${data.courses.map(c=>`<option>${c.code}</option>`).join('')}</select></div><div class="field"><label>Due date</label><input id="newTaskDue" type="date" value="2026-12-15"></div><div class="field"><label>Priority</label><select id="newTaskPriority"><option>High</option><option selected>Medium</option><option>Low</option></select></div></div><div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="saveTask()">Save task</button></div>`)}
function showNoteModal(id=null){const n=data.notes.find(x=>x.id===id);modal(`<div class="modal-head"><h2>${n?'Edit note':'Create quick note'}</h2><button class="close-btn" onclick="closeModal()">×</button></div><div class="form-grid"><div class="field full"><label>Note title</label><input id="noteTitle" value="${esc(n?.title||'')}" placeholder="Enter note title"></div><div class="field full"><label>Related course</label><select id="noteCourse">${data.courses.map(c=>`<option ${c.code===n?.course?'selected':''}>${c.code}</option>`).join('')}</select></div><div class="field full"><label>Note content</label><textarea id="noteBody" placeholder="Write your academic note...">${esc(n?.body||'')}</textarea></div></div><div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="saveNote(${id||'null'})">Save note</button></div>`)}
function getVal(id){return document.getElementById(id)?.value?.trim()||''}
function currentAnnouncement(){const type=getVal('announceType');const course=getVal('announceCourse');const number=getVal('number');const topic=getVal('topic');const date=getVal('date');const start=getVal('start');const end=getVal('end');const syllabus=getVal('syllabus');const details=getVal('details');let title='';if(type==='Class Test')title=`${number||'Class Test'} – ${course}`;else if(type==='Class')title=`${number||'Class'} – ${course}`;else if(type==='Midterm Exam'||type==='Final Exam')title=`${type} – ${course}`;else if(type==='Assignment')title=`${number||'Assignment'} – ${course}`;else if(type==='Lab')title=`${number||'Lab Session'} – ${course}`;else if(type==='Project')title=`Project Announcement – ${course}`;else title=topic||`General Announcement – ${course}`;return {course,type,title,topic,number,date,start,end,syllabus,details,room:getVal('room'),deadline:getVal('deadline')}}
function updateAnnouncementPreview(){const a=currentAnnouncement();const course=data.courses.find(c=>c.code===a.course);const p=document.getElementById('announcePreview');if(!p)return;const date=a.date?new Date(a.date+'T00:00:00').toLocaleDateString('en-GB',{day:'numeric',month:'long',year:'numeric'}):'Date not set';const time=a.start?(a.start+(a.end?' – '+a.end:'')):'Time not set';p.innerHTML=`<span class="tag red">${esc(a.course)} · ${esc(a.type.toUpperCase())}</span><h3>${esc(a.title)}</h3><div class="preview-detail">▤ ${esc(course?.name||'Course')}</div>${a.topic?`<div class="preview-detail">✦ Topic: ${esc(a.topic)}</div>`:''}${a.number?`<div class="preview-detail"># ${esc(a.number)}</div>`:''}<div class="preview-detail">▦ ${esc(date)}</div><div class="preview-detail">◷ ${esc(time)}</div>${a.syllabus?`<div class="preview-detail">▧ Syllabus: ${esc(a.syllabus)}</div>`:''}${a.room?`<div class="preview-detail">⌖ ${esc(a.room)}</div>`:''}${a.details?`<p class="small muted">${esc(a.details)}</p>`:''}<p class="small muted">Published by Course Representative · Preview only</p>`}
function publishAnnouncement(e){e.preventDefault();const a=currentAnnouncement();if(!a.course||!a.type)return toast('Select a course and announcement type.');if(['Class Test','Class','Midterm Exam','Final Exam','Assignment','Lab','Project'].includes(a.type)&&!a.date)return toast('Select the event date before publishing.');if(!a.topic&&['Class Test','Class','Assignment','Lab','Project'].includes(a.type))return toast('Enter the topic or title.');const record={id:Date.now(),...a,status:'Published',created:new Date().toISOString().slice(0,10)};data.announcements.unshift(record);data.notifications.unshift({id:Date.now()+1,title:'New '+a.type+' announcement',text:`${a.title} · ${a.course}`,date:'Just now',read:false});persist();toast('Announcement published in this demo. Feed, calendar and notification records updated.');nav('cr');}
function resetAnnouncement(){renderPage('cr-announcement')}
function renderCurrent(){const page=location.hash.replace('#','')||'dashboard';if(document.getElementById(`page-${page}`))nav(page);else nav('dashboard')}


document.addEventListener('change',async function(event){
 if(event.target&&event.target.id==='batchCommunityPicker'&&window.CampusSphereAuth?.isLive()){
  try{await refreshLiveBatchData(event.target.value);renderPage('batch-community')}
  catch(err){toast(err.message)}
 }
 if(event.target&&event.target.id==='academicDepartmentSelect'&&window.CampusSphereAuth?.isLive()){
  data.academicCatalog.loaded=false;
  await loadAcademicCatalogue(event.target.value,null);
 }
 if(event.target&&event.target.id==='academicTermSelect'&&window.CampusSphereAuth?.isLive()){
  data.academicCatalog.loaded=false;
  await loadAcademicCatalogue(data.academicCatalog.departmentId,event.target.value);
 }
});

document.addEventListener('click',async e=>{
 if(e.target.closest('#settingsTheme')){document.body.classList.toggle('dark');return;}
 const navBtn=e.target.closest('[data-page]');if(navBtn){nav(navBtn.dataset.page);return}
 const typeBtn=e.target.closest('[data-type]');if(typeBtn){document.querySelectorAll('[data-type]').forEach(b=>b.classList.toggle('selected',b===typeBtn));document.getElementById('announceType').value=typeBtn.dataset.type;document.getElementById('dynamicFields').innerHTML=dynamicFields(typeBtn.dataset.type);updateAnnouncementPreview();return}
 const pick=e.target.closest('[data-course-pick]');if(pick){document.querySelectorAll('[data-course-pick]').forEach(x=>x.classList.toggle('selected',x===pick));document.getElementById('announceCourse').value=pick.dataset.coursePick;updateAnnouncementPreview();return}
 const action=e.target.closest('[data-action]');if(!action)return;const rawId=action.dataset.id;const act=action.dataset.action,id=rawId&&Number.isNaN(Number(rawId))?rawId:Number(rawId);
 if(act==='add-task')showTaskModal();
 if(act==='add-note')showNoteModal();
 if(act==='edit-note')showNoteModal(id);
 if(act==='delete-note'){if(window.CampusSphereAuth?.isLive()){try{await window.CampusSphereAuth.deleteNote(id)}catch(err){return toast(err.message)}}data.notes=data.notes.filter(n=>String(n.id)!==String(id));persist();renderPage('notes');toast('Note deleted.')}
 if(act==='save-material'){if(action.closest('dialog'))closeModal();saveMaterialToNotes(id);}
 if(act==='unsave-material'){data.savedMaterials=data.savedMaterials.filter(x=>x.materialId!==id);persist();renderPage('notes');toast('Removed from your personal workspace.')}
 if(act==='download-material')downloadMaterial(id);
 if(act==='open-saved-material')window.CampusSphereMaterials?.download(id);
 if(act==='join-batch'){if(window.CampusSphereAuth?.isLive()){showBatchJoinModal()}else{data.batchCommunity.joined=true;persist();renderPage('batch-community');toast('You joined the official semester community.')}}
 if(act==='open-batch-course'){data.selectedLibraryCourse=action.dataset.course;nav('library')}
 if(act==='batch-audit-log'&&window.CampusSphereAuth?.isLive()&&data.activeBatch)openBatchAuditLog(data.activeBatch.id);
  if(act==='manage-batch-staff')showBatchStaffModal();
 if(act==='create-batch')showBatchCreateModal();
 if(act==='create-batch-announcement')showBatchAnnouncementModal();
 if(act==='edit-batch-announcement'&&window.CampusSphereAuth?.isLive())showBatchAnnouncementModal(id);
 if(act==='cancel-batch-announcement'&&window.CampusSphereAuth?.isLive())cancelBatchAnnouncement(id);
 if(act==='add-personal-calendar-event'&&window.CampusSphereAuth?.isLive())showPersonalCalendarEventModal();
 if(act==='edit-personal-calendar-event'&&window.CampusSphereAuth?.isLive())showPersonalCalendarEventModal(id);
 if(act==='delete-personal-calendar-event'&&window.CampusSphereAuth?.isLive())deletePersonalCalendarEvent(id);
 if(act==='refresh-personal-calendar'&&window.CampusSphereAuth?.isLive())refreshPersonalCalendar();
 if(act==='save-personal-calendar-event'&&window.CampusSphereAuth?.isLive())savePersonalCalendarEvent(action.dataset.id||null);
 if(act==='copy-batch-code'){const code=action.dataset.code||'';if(code&&navigator.clipboard?.writeText){navigator.clipboard.writeText(code).then(()=>toast('Invite code copied.')).catch(()=>toast('Invite code: '+code))}else toast('Invite code: '+code)}
 if(act==='submit-batch-announcement')publishBatchAnnouncement();
 if(act==='delete-task'){if(window.CampusSphereAuth?.isLive()){try{await window.CampusSphereAuth.deleteTask(id)}catch(err){return toast(err.message)}}data.tasks=data.tasks.filter(t=>String(t.id)!==String(id));persist();renderPage('tasks');toast('Task deleted.')}
 
 if(act==='add-personal-file')showPersonalFileModal();
 if(act==='refresh-personal-files'){data.personalFilesLoaded=false;await loadPersonalFiles()}
 if(act==='download-personal-file')await downloadPersonalFile(id);
 if(act==='delete-personal-file')await deletePersonalFile(id);
 if(act==='refresh-academic-catalogue'){data.academicCatalog.loaded=false;await loadAcademicCatalogue(data.academicCatalog.departmentId,data.academicCatalog.termId)}
 if(act==='add-academic-university')showAcademicUniversityModal();
 if(act==='add-academic-department')showAcademicDepartmentModal();
 if(act==='add-academic-program')showAcademicProgramModal();
 if(act==='add-academic-term')showAcademicTermModal();
 if(act==='add-academic-course')showAcademicCourseModal();
 if(act==='add-academic-offering')showAcademicOfferingModal();
 if(act==='create-official-community')showOfficialCommunityModal();
 if(act==='assign-department-admin')showDepartmentAdminModal();
 if(act==='academic-save-university'){
  const name=getVal('academicName'),slug=getVal('academicSlug');
  if(!name||!slug)return toast('Enter the university name and URL slug.');
  try{await window.CampusSphereAuth.createAcademicUniversity({name:name,slug:slug,countryCode:getVal('academicCountry')||'BD'});closeModal();data.academicCatalog.loaded=false;await loadAcademicCatalogue();toast('University added.')}
  catch(err){toast(err.message)}
 }
 if(act==='academic-save-department'){
  const name=getVal('academicTitle'),code=getVal('academicCode'),universityId=getVal('academicUniversityId');
  if(!name||!code)return toast('Enter the department name and code.');
  try{await window.CampusSphereAuth.createAcademicDepartment({universityId:universityId,name:name,code:code,description:getVal('academicDescription')});closeModal();data.academicCatalog.loaded=false;await loadAcademicCatalogue();toast('Department added.')}
  catch(err){toast(err.message)}
 }
 if(act==='academic-save-program'){
  const name=getVal('academicTitle'),code=getVal('academicCode');
  if(!name||!code||!data.academicCatalog.departmentId)return toast('Enter the program details.');
  try{await window.CampusSphereAuth.createAcademicProgram({departmentId:data.academicCatalog.departmentId,name:name,code:code,degreeLevel:getVal('academicDegree'),durationSemesters:Number(getVal('academicDuration'))||null});closeModal();data.academicCatalog.loaded=false;await loadAcademicCatalogue(data.academicCatalog.departmentId);toast('Academic program added.')}
  catch(err){toast(err.message)}
 }
 if(act==='academic-save-term'){
  const year=getVal('academicYear'),term=getVal('academicTermName');
  if(!year||!term||!data.academicCatalog.departmentId)return toast('Enter the academic year and term name.');
  try{await window.CampusSphereAuth.createAcademicTerm({
   departmentId:data.academicCatalog.departmentId,programId:getVal('academicProgramId')||null,
   academicYear:year,termName:term,semesterNumber:Number(getVal('academicSemesterNumber'))||null,
   startsOn:getVal('academicStartsOn')||null,endsOn:getVal('academicEndsOn')||null,status:getVal('academicTermStatus')
  });closeModal();data.academicCatalog.loaded=false;await loadAcademicCatalogue(data.academicCatalog.departmentId);toast('Academic term added.')}
  catch(err){toast(err.message)}
 }
 if(act==='academic-save-course'){
  const title=getVal('academicTitle'),code=getVal('academicCode');
  if(!title||!code||!data.academicCatalog.departmentId)return toast('Enter the course code and title.');
  try{await window.CampusSphereAuth.createAcademicCourse({
   departmentId:data.academicCatalog.departmentId,code:code,title:title,
   credits:Number(getVal('academicCredits'))||0,description:getVal('academicDescription')
  });closeModal();data.academicCatalog.loaded=false;await loadAcademicCatalogue(data.academicCatalog.departmentId);toast('Course added to the catalogue.')}
  catch(err){toast(err.message)}
 }
 if(act==='academic-save-offering'){
  const courseId=getVal('academicOfferingCourse'),termId=getVal('academicOfferingTerm');
  if(!courseId||!termId)return toast('Select a course and academic term.');
  try{await window.CampusSphereAuth.createAcademicOffering({
   academicTermId:termId,courseId:courseId,sectionCode:getVal('academicSection')||'A',
   instructorName:getVal('academicInstructor'),capacity:Number(getVal('academicCapacity'))||null
  });closeModal();data.academicCatalog.loaded=false;await loadAcademicCatalogue(data.academicCatalog.departmentId,termId);toast('Course offering created and linked to the official batch when available.')}
  catch(err){toast(err.message)}
 }
 if(act==='academic-save-official-community'){
  const name=getVal('academicCommunityName');
  if(!name||!data.academicCatalog.termId)return toast('Enter a community name.');
  try{
   const batch=await window.CampusSphereAuth.createOfficialBatchCommunity(data.academicCatalog.termId,{name:name,description:getVal('academicCommunityDescription')});
   await refreshLiveBatchData(batch.id);
   closeModal();data.academicCatalog.loaded=false;await loadAcademicCatalogue(data.academicCatalog.departmentId,data.academicCatalog.termId);
   toast('Official batch community created. Invite code: '+batch.inviteCode);
  }catch(err){toast(err.message)}
 }
 if(act==='academic-save-department-admin'){
  const userId=getVal('academicAdminUserId');
  if(!userId||!data.academicCatalog.departmentId)return toast('Enter an account user ID.');
  try{await window.CampusSphereAuth.assignDepartmentAdministrator(data.academicCatalog.departmentId,userId);closeModal();data.academicCatalog.loaded=false;await loadAcademicCatalogue(data.academicCatalog.departmentId);toast('Department administrator assigned.')}
  catch(err){toast(err.message)}
 }
 if(act==='revoke-department-admin'){
  if(!confirm('Revoke this department administrator assignment?'))return;
  try{await window.CampusSphereAuth.revokeDepartmentAdministrator(data.academicCatalog.departmentId,id);data.academicCatalog.loaded=false;await loadAcademicCatalogue(data.academicCatalog.departmentId);toast('Department administrator assignment revoked.')}
  catch(err){toast(err.message)}
 }
 if(act==='enroll-academic-offering'){
  if(!data.activeBatch||!data.activeBatch.official)return toast('Join the matching official batch community before enrolling.');
  try{await window.CampusSphereAuth.enrollAcademicCourse(id,data.activeBatch.id);data.academicCatalog.loaded=false;await loadAcademicCatalogue(data.academicCatalog.departmentId,data.academicCatalog.termId);toast('Course enrollment saved.')}
  catch(err){toast(err.message)}
 }
 if(act==='drop-academic-enrollment'){
  if(!confirm('Drop this course enrollment?'))return;
  try{await window.CampusSphereAuth.dropAcademicCourse(id);data.academicCatalog.loaded=false;await loadAcademicCatalogue(data.academicCatalog.departmentId,data.academicCatalog.termId);toast('Course enrollment dropped.')}
  catch(err){toast(err.message)}
 }
if(act==='save-profile'){
  const v=getVal('profileName');
  if(!v)return toast('Enter your display name.');
  if(window.CampusSphereAuth?.isLive()){
   try{data.profile=await window.CampusSphereAuth.updateProfile({fullName:v});data.name=data.profile.fullName}
   catch(err){return toast(err.message)}
  }else data.name=v;
  persist();updateRoleUI();renderPage('profile');
  toast(window.CampusSphereAuth?.isLive()?'Your profile name was saved.':'Demo profile updated.');
 }
 if(act==='reset-announcement')resetAnnouncement();
 if(act==='preview-announcement'){updateAnnouncementPreview();toast('Announcement preview refreshed.')}
 if(act==='demo-upload')modal(`<div class="modal-head"><h2>Add a demo file record</h2><button class="close-btn" onclick="closeModal()">×</button></div><p class="muted small">This records a sample file name only. No file is transferred to cloud storage in this preview.</p><div class="field"><label>File name</label><input id="demoFileName" placeholder="e.g. Lab_Report.pdf"></div><div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="addDemoFile()">Add record</button></div>`);
 if(act==='delete-file'){data.files=data.files.filter(f=>f.id!==id);persist();renderPage('files');toast('File record removed.')}
 if(act==='upload-material'){if(!canManageBatch())return toast('Only the appointed CR, ACR or administrator can publish shared materials.');modal(`<div class="modal-head"><h2>Upload semester material</h2><button class="close-btn" onclick="closeModal()">×</button></div><p class="muted small">The material is placed inside the selected course in ${esc(data.batchCommunity.name)}. Students can save it to My Notes with one click.</p><div class="form-grid"><div class="field full"><label>Material title</label><input id="matTitle" placeholder="e.g. Linear Block Codes — Lecture Notes"></div><div class="field"><label>Course</label><select id="matCourse">${data.courses.filter(c=>data.role==='admin'||canManageCourse(c.code)).map(c=>`<option>${c.code}</option>`).join('')}</select></div><div class="field"><label>Category</label><select id="matCategory"><option>Lecture Notes</option><option>Lecture Slides</option><option>Previous Questions</option><option>Class Test Questions</option><option>Lab Materials</option><option>Lab Reports</option><option>Assignments</option><option>Project Resources</option><option>Books & References</option><option>Other Resources</option></select></div><div class="field full"><label>Choose document</label><input id="matFile" type="file" accept=".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.png,.jpg,.jpeg,.zip"><span class="hint">Local preview stores the selected file in this browser (up to 20 MB). Online cloud upload will be enabled after storage credentials are connected.</span></div><div class="field full"><label>Short description (optional)</label><textarea id="matDescription" placeholder="What does this resource contain?"></textarea></div></div><div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="addMaterial()">Publish to course</button></div>`)}
 if(act==='material-view'){const m=data.materials.find(x=>x.id===id);if(!m)return;modal(`<div class="modal-head"><h2>Material details</h2><button class="close-btn" onclick="closeModal()">×</button></div><h3>${esc(m.title)}</h3><p class="muted small">${esc(m.course)} · ${esc(m.category)} · ${esc(m.semester||data.batchCommunity.semester)}</p><div class="notice-box">Uploaded by ${esc(m.uploader)} on ${esc(m.date)}. ${m.blobKey?'The file is stored in this browser for the local preview.':'This sample resource contains metadata only; attach a real file through the CR/ACR upload form.'}</div><div class="form-actions">${m.blobKey?`<button class="btn btn-outline" data-action="download-material" data-id="${m.id}">Download file</button>`:''}${isMaterialSaved(m.id)?'<span class="tag green">Saved to My Notes</span>':`<button class="btn btn-primary" data-action="save-material" data-id="${m.id}">＋ Save to My Notes</button>`}</div>`)}
  if(act==='create-group'){
   if(window.CampusSphereAuth?.isLive()&&!data.activeBatch)return toast('Join a batch community before creating a study group.');
   modal('<div class="modal-head"><h2>Create study group</h2><button class="close-btn" onclick="closeModal()">×</button></div>'+
    '<div class="form-grid"><div class="field full"><label>Group name</label><input id="groupName" maxlength="100" placeholder="e.g. Information Theory Study Circle"></div>'+
    '<div class="field full"><label>Description</label><textarea id="groupDescription" maxlength="1000" placeholder="What will this group study or work on?"></textarea></div>'+
    '<div class="field"><label>Group type</label><select id="groupType"><option value="STUDY">Study Group</option><option value="PROJECT">Project Group</option><option value="EXAM_PREPARATION">Exam Preparation</option></select></div>'+
    '<div class="field"><label>Visibility</label><select id="groupVisibility"><option value="OPEN">Open to batch</option><option value="INVITE_ONLY">Invite code required</option></select></div></div>'+
    '<div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="addGroup()">Create group</button></div>');
  }
  if(act==='group-open'&&window.CampusSphereAuth?.isLive())openStudyGroup(id);
  if(act==='group-join-code'&&window.CampusSphereAuth?.isLive())showStudyGroupCodeJoin();
  if(act==='group-join'&&window.CampusSphereAuth?.isLive())showStudyGroupJoin(id);
  if(act==='group-add-comment'&&window.CampusSphereAuth?.isLive())showGroupCommentModal(action.dataset.groupId,id);
  if(act==='group-leave'&&window.CampusSphereAuth?.isLive())leaveStudyGroup(id);
  if(act==='group-delete'&&window.CampusSphereAuth?.isLive())deleteStudyGroup(id);
  if(act==='group-report'&&window.CampusSphereAuth?.isLive())showGroupReportModal(action.dataset.groupId,id,action.dataset.commentId||null);
  if(act==='group-moderation'&&window.CampusSphereAuth?.isLive())openStudyGroupModeration(id);
  if(act==='group-report-dismiss'&&window.CampusSphereAuth?.isLive())reviewStudyGroupReport(action.dataset.groupId,id,false);
  if(act==='group-report-remove'&&window.CampusSphereAuth?.isLive())reviewStudyGroupReport(action.dataset.groupId,id,true);
  if(act==='group-attachment-download'&&window.CampusSphereAuth?.isLive())downloadStudyGroupAttachment(action.dataset.path,action.dataset.name);
  if(act==='group-attachment-delete'&&window.CampusSphereAuth?.isLive())deleteStudyGroupAttachment(action.dataset.groupId,id,action.dataset.path);
  if(act==='group-post-remove'&&window.CampusSphereAuth?.isLive())removeStudyGroupPost(action.dataset.groupId,id);
  if(act==='group-comment-remove'&&window.CampusSphereAuth?.isLive())removeStudyGroupComment(action.dataset.groupId,action.dataset.postId,id);
 if(act==='open-course'){const c=data.courses.find(x=>x.id===action.dataset.id);modal(`<div class="modal-head"><h2>${esc(c.code)}</h2><button class="close-btn" onclick="closeModal()">×</button></div><h3>${esc(c.name)}</h3><p class="muted small">${esc(c.teacher)} · ${c.members} members · CR: ${esc(c.cr)}</p><h4>Recent course updates</h4>${data.announcements.filter(a=>a.course===c.code).map(a=>`<div class="course-row"><div class="row-main"><strong>${esc(a.title)}</strong><span>${esc(a.date)} · ${esc(a.status)}</span></div></div>`).join('')||'<p class="muted small">No announcements yet.</p>'}<div class="form-actions"><button class="btn btn-primary" onclick="closeModal()">Close</button></div>`)}
 if(act==='view-members')modal(`<div class="modal-head"><h2>Course members</h2><button class="close-btn" onclick="closeModal()">×</button></div><p class="muted small">Sample member list for ETE-3522.</p>${['Zihad · CR','Nusrat Jahan','Tanim Ahmed','Mim Akter','Rafi Ahmed'].map(n=>`<div class="course-row"><div class="avatar">${initials(n)}</div><div class="row-main"><strong>${esc(n)}</strong><span>ETE-3522 member</span></div></div>`).join('')}`)
 if(act==='integration-info')modal(`<div class="modal-head"><h2>${esc(action.dataset.name)} integration</h2><button class="close-btn" onclick="closeModal()">×</button></div><div class="notice-box">This integration is not connected in the offline prototype. For live use, configure credentials and OAuth/bot settings securely on the Java backend. Do not paste secrets into this demo.</div><div class="form-actions"><button class="btn btn-primary" onclick="closeModal()">Understood</button></div>`)
 if(act==='read-all'){
   if(window.CampusSphereAuth?.isLive()){
    try{await window.CampusSphereAuth.markAllNotificationsRead();await refreshLiveBatchData(data.activeBatchId)}
    catch(err){return toast(err.message)}
   }else data.notifications.forEach(n=>n.read=true);
   persist();renderPage('notifications');toast('All notifications marked as read.');
  }
  if(act==='read-notification'&&window.CampusSphereAuth?.isLive()){
   try{await window.CampusSphereAuth.markNotificationRead(id);await refreshLiveBatchData(data.activeBatchId);renderPage('notifications')}
   catch(err){return toast(err.message)}
  }
 if(act==='reset-demo'){if(confirm('Reset all local demo data to the original sample?')){localStorage.removeItem(KEY);data=structuredClone(seed);persist();nav('dashboard');toast('Demo data reset.') }}
});
document.addEventListener('change',async e=>{
 if(e.target.id==='roleSelect'){data.role=e.target.value;persist();updateRoleUI();if(data.role==='cr'||data.role==='acr')nav('cr');else if(data.role==='admin')nav('admin');else nav('dashboard');toast(`Preview role changed to ${data.role}.`)}
 if(e.target.matches('.task-check')){const rawTaskId=e.target.dataset.task;const taskId=Number.isNaN(Number(rawTaskId))?rawTaskId:Number(rawTaskId);const t=data.tasks.find(x=>String(x.id)===String(taskId));if(t){t.done=e.target.checked;if(window.CampusSphereAuth?.isLive()){try{await window.CampusSphereAuth.updateTask(t.id,{title:t.title,courseCode:t.course,description:'',dueDate:t.due==='No deadline'?null:t.due,priority:t.priority,done:t.done})}catch(err){t.done=!t.done;e.target.checked=t.done;return toast(err.message)}}}persist();const p=document.querySelector('.page.active').id.replace('page-','');renderPage(p)}
 if(e.target.id==='materialSearch'){const v=e.target.value;document.getElementById('page-library').innerHTML=renderLibrary(v)}
 if(e.target.id==='libraryCourseFilter'){data.selectedLibraryCourse=e.target.value;persist();document.getElementById('page-library').innerHTML=renderLibrary(getVal('materialSearch'))}
 if(e.target.id==='announceCourse')updateAnnouncementPreview();
});
document.addEventListener('input',e=>{if(e.target.closest('#dynamicFields')||['announceCourse'].includes(e.target.id))updateAnnouncementPreview();});
document.addEventListener('submit',e=>{
 if(e.target.id==='announcementForm')publishAnnouncement(e);
 if(e.target.id==='personalFileForm')uploadPersonalFile(e);
});
document.getElementById('mobileMenu').addEventListener('click',()=>document.getElementById('sidebar').classList.toggle('open'));
document.getElementById('themeToggle').addEventListener('click',()=>document.body.classList.toggle('dark'));
document.getElementById('globalSearch').addEventListener('keydown',e=>{if(e.key==='Enter'){const q=e.target.value.toLowerCase();if(!q)return;const found=data.courses.find(c=>`${c.code} ${c.name}`.toLowerCase().includes(q));if(found){nav('courses');toast(`Found ${found.code} in My Courses.`)}else{nav('library');document.getElementById('materialSearch').value=q;document.getElementById('page-library').innerHTML=renderLibrary(q)}}});
window.closeModal=closeModal;window.saveTask=saveTask;window.saveNote=saveNote;
window.addDemoFile=function(){const n=getVal('demoFileName');if(!n)return toast('Enter a file name.');data.files.unshift({id:Date.now(),name:n,size:'Demo record',date:new Date().toLocaleDateString()});persist();closeModal();renderPage('files');toast('Demo file record added.')};
async function saveMaterialToNotes(id){const m=data.materials.find(x=>x.id===id);if(!m)return;if(isMaterialSaved(id))return toast('This material is already in My Notes.');data.savedMaterials.unshift({id:Date.now(),materialId:m.id,title:m.title,course:m.course,category:m.category,sourceName:data.batchCommunity.name,savedAt:new Date().toLocaleDateString()});persist();const active=document.querySelector('.page.active')?.id.replace('page-','');if(active)renderPage(active);toast(`${m.title} saved under ${m.course} in My Notes.`)}
async function downloadMaterial(id){const m=data.materials.find(x=>x.id===id);if(!m)return;if(!m.blobKey)return toast('No local file is attached to this material.');try{const blob=await readLocalFile(m.blobKey);if(!blob)return toast('The local file is no longer available in this browser.');const url=URL.createObjectURL(blob),a=document.createElement('a');a.href=url;a.download=m.fileName||m.title;a.click();setTimeout(()=>URL.revokeObjectURL(url),1500)}catch(e){toast('Browser file storage is unavailable. Use the online storage integration for shared files.') }}
function showDemoBatchStaffModal(){modal(`<div class="modal-head"><h2>Assign semester CR and ACRs</h2><button class="close-btn" onclick="closeModal()">×</button></div><p class="muted small">Demo administrator control. In the live system, appointments must be saved and enforced by the backend.</p><div class="field"><label>Course Representative</label><select id="batchCrName">${data.batchCommunity.memberNames.map(n=>`<option ${n===data.batchCommunity.cr?'selected':''}>${esc(n)}</option>`).join('')}</select></div><div class="field" style="margin-top:12px"><label>Assistant Course Representatives</label><div class="staff-picker">${data.batchCommunity.memberNames.filter(n=>n!==data.batchCommunity.cr).map(n=>`<label><input type="checkbox" class="batch-acr-check" value="${esc(n)}" ${data.batchCommunity.acrs.includes(n)?'checked':''}> ${esc(n)}</label>`).join('')}</div></div><div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="saveBatchStaff()">Save appointments</button></div>`)}
window.saveBatchStaff=function(){const cr=getVal('batchCrName');const acrs=[...document.querySelectorAll('.batch-acr-check:checked')].map(x=>x.value).filter(n=>n!==cr);if(!cr)return toast('Select a CR.');data.batchCommunity.cr=cr;data.batchCommunity.acrs=acrs;persist();closeModal();renderPage('admin');toast('Demo CR/ACR appointments updated.')};
window.addMaterial=async function(){if(window.CampusSphereAuth?.isLive())return toast('Cloud material publishing is not enabled yet. The Batch Community announcement service is live.');if(!canManageBatch())return toast('Only an appointed CR, ACR or administrator can publish shared materials.');const title=getVal('matTitle'),f=document.getElementById('matFile')?.files?.[0],course=getVal('matCourse'),category=getVal('matCategory');if(!title)return toast('Enter a material title.');if(!course||!category)return toast('Select a course and category.');if(f&&f.size>20*1024*1024)return toast('The local preview limit is 20 MB per file.');const id=Date.now();let blobKey=null;if(f){try{await storeLocalFile(`material-${id}`,f);blobKey=`material-${id}`}catch(err){return toast('Could not save the file in this browser. Try the local web launcher or use cloud storage later.')}}const record={id,title,course,category,format:f?f.name.split('.').pop().toUpperCase():'LINK',size:f?formatBytes(f.size):'No file attached',uploader:data.role==='acr'?'Nusrat Jahan':data.name,date:new Date().toLocaleDateString(),semester:data.batchCommunity.semester,communityId:data.batchCommunity.id,description:getVal('matDescription'),fileName:f?.name||null,blobKey,status:'Published'};data.materials.unshift(record);persist();closeModal();renderPage('batch-community');toast('Material published to '+course+'. Students can save it to My Notes.')};
window.addGroup=async function(){
 const name=getVal('groupName');
 if(!name)return toast('Enter a group name.');
 if(window.CampusSphereAuth?.isLive()){
  if(!data.activeBatch)return toast('Join a batch community before creating a group.');
  try{
   const saved=await window.CampusSphereAuth.createStudyGroup(data.activeBatch.id,{
    name:name,
    description:getVal('groupDescription'),
    groupType:getVal('groupType'),
    visibility:getVal('groupVisibility')
   });
   await refreshLiveBatchData(data.activeBatch.id);
   closeModal();
   renderPage('groups');
   toast(saved.inviteCode?'Group created. Invite code: '+saved.inviteCode:'Group created successfully.');
  }catch(err){toast(err.message)}
  return;
 }
 data.groups.unshift({id:Date.now(),name:name,members:1,kind:getVal('groupType'),role:'Owner'});
 persist();
 closeModal();
 renderPage('groups');
 toast('Demo study group created.');
};

function showStudyGroupCodeJoin(){
 if(!data.activeBatch)return toast('Join a batch community first.');
 modal('<div class="modal-head"><h2>Join with invite code</h2><button class="close-btn" onclick="closeModal()">×</button></div>'+
  '<p class="muted small">Enter the private group code shared by another batch member.</p>'+
  '<div class="field"><label>Invite code</label><input id="studyGroupBatchInviteCode" maxlength="16" placeholder="Group invite code"></div>'+
  '<div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="submitStudyGroupCodeJoin()">Join group</button></div>');
}
window.submitStudyGroupCodeJoin=async function(){
 const code=getVal('studyGroupBatchInviteCode');
 if(!code)return toast('Enter the invite code.');
 try{
  await window.CampusSphereAuth.joinStudyGroupByInviteCode(data.activeBatch.id,code);
  await refreshLiveBatchData(data.activeBatch.id);
  closeModal();renderPage('groups');toast('You joined the private study group.');
 }catch(err){toast(err.message)}
};
function showStudyGroupJoin(groupId){
 const group=(data.groups||[]).find(g=>String(g.id)===String(groupId));
 if(!group)return;
 if(group.visibility!=='INVITE_ONLY'){joinStudyGroup(groupId,'');return}
 modal('<div class="modal-head"><h2>Join private study group</h2><button class="close-btn" onclick="closeModal()">×</button></div>'+
  '<p class="muted small">Enter the invite code shared by the group owner.</p>'+
  '<div class="field"><label>Invite code</label><input id="studyGroupInviteCode" maxlength="16" placeholder="Group invite code"></div>'+
  '<div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="submitStudyGroupJoin(\''+esc(groupId)+'\')">Join group</button></div>');
}
window.submitStudyGroupJoin=async function(groupId){
 await joinStudyGroup(groupId,getVal('studyGroupInviteCode'));
};
async function joinStudyGroup(groupId,inviteCode){
 try{
  await window.CampusSphereAuth.joinStudyGroup(groupId,inviteCode||'');
  await refreshLiveBatchData(data.activeBatchId);
  closeModal();
  renderPage('groups');
  toast('You joined the study group.');
 }catch(err){toast(err.message)}
}

function studyGroupAttachmentMime(file){
 const allowed=[
  'application/pdf','application/msword',
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
  'application/vnd.ms-powerpoint',
  'application/vnd.openxmlformats-officedocument.presentationml.presentation',
  'application/vnd.ms-excel',
  'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
  'image/png','image/jpeg','text/plain','application/zip','application/x-zip-compressed'
 ];
 if(allowed.includes(String(file.type||'').toLowerCase()))return String(file.type).toLowerCase();
 const ext=(file.name.split('.').pop()||'').toLowerCase();
 const byExt={
  pdf:'application/pdf',doc:'application/msword',
  docx:'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
  ppt:'application/vnd.ms-powerpoint',
  pptx:'application/vnd.openxmlformats-officedocument.presentationml.presentation',
  xls:'application/vnd.ms-excel',
  xlsx:'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
  png:'image/png',jpg:'image/jpeg',jpeg:'image/jpeg',txt:'text/plain',zip:'application/zip'
 };
 return byExt[ext]||'';
}
function studyGroupSafeFileName(fileName){
 return String(fileName||'file').normalize('NFKD')
  .replace(/[^A-Za-z0-9 _.,'!&$@=;:+?()\-]/g,'_')
  .replace(/\s+/g,'_').replace(/\.\.+/g,'.').replace(/^\.+/,'').slice(-150)||'file';
}
function studyGroupIsModerator(group){
 return group.memberRole==='OWNER'||['CR','ACR'].includes(activeBatchRole())||data.role==='admin';
}
async function removeStudyGroupAttachmentObject(groupId,attachment){
 await window.CampusSphereAuth.removeStudyGroupAttachmentObject(attachment.storagePath);
 await window.CampusSphereAuth.deleteStudyGroupAttachment(groupId,attachment.id);
}
async function openStudyGroup(groupId){
 try{
  const group=(data.groups||[]).find(g=>String(g.id)===String(groupId));
  if(!group)return;
  const [posts,members]=await Promise.all([
   window.CampusSphereAuth.listStudyGroupPosts(groupId),
   window.CampusSphereAuth.listStudyGroupMembers(groupId)
  ]);
  const [comments,attachments]=await Promise.all([
   Promise.all(posts.map(post=>window.CampusSphereAuth.listStudyGroupComments(groupId,post.id))),
   Promise.all(posts.map(post=>window.CampusSphereAuth.listStudyGroupAttachments(groupId,post.id)))
  ]);
  const currentUser=window.CampusSphereAuth.userId();
  const moderator=studyGroupIsModerator(group);
  const canParticipate=group.memberRole!=='NOT_JOINED';
  const postHtml=posts.map((post,index)=>{
   const replies=(comments[index]||[]).map(comment=>{
    return '<div class="group-comment"><div class="panel-head"><strong>'+esc(comment.authorName||'Member')+'</strong><span class="small muted">'+esc((comment.createdAt||'').slice(0,16).replace('T',' '))+'</span></div>'+
     '<p>'+esc(comment.body)+'</p><div class="group-inline-actions">'+
     (canParticipate?'<button class="action-link" data-action="group-report" data-id="'+esc(post.id)+'" data-group-id="'+esc(groupId)+'" data-comment-id="'+esc(comment.id)+'">Report reply</button>':'')+
     (moderator?'<button class="action-link danger-link" data-action="group-comment-remove" data-id="'+esc(comment.id)+'" data-post-id="'+esc(post.id)+'" data-group-id="'+esc(groupId)+'">Remove</button>':'')+
     '</div></div>';
   }).join('');
   const files=(attachments[index]||[]).map(file=>{
    const canDelete=moderator||String(file.uploaderId)===String(currentUser);
    return '<div class="group-attachment"><span class="attachment-icon">↧</span><div class="row-main"><strong>'+esc(file.fileName)+'</strong><span>'+esc((file.sizeBytes/1024/1024).toFixed(2))+' MB · '+esc(file.mimeType)+'</span></div>'+
     '<button class="action-link" data-action="group-attachment-download" data-id="'+esc(file.id)+'" data-group-id="'+esc(groupId)+'" data-path="'+esc(file.storagePath)+'" data-name="'+esc(file.fileName)+'">Download</button>'+
     (canDelete?'<button class="action-link danger-link" data-action="group-attachment-delete" data-id="'+esc(file.id)+'" data-group-id="'+esc(groupId)+'" data-path="'+esc(file.storagePath)+'">Remove</button>':'')+
     '</div>';
   }).join('');
   return '<article class="group-post"><div class="panel-head"><strong>'+esc(post.authorName||'Member')+'</strong><span class="small muted">'+esc((post.createdAt||'').slice(0,16).replace('T',' '))+'</span></div>'+
    '<p>'+esc(post.content)+'</p>'+
    (files?'<div class="group-attachments"><div class="small muted">Attachments</div>'+files+'</div>':'')+
    '<div class="group-comments">'+(replies||'<span class="small muted">No replies yet.</span>')+'</div>'+
    '<div class="group-inline-actions">'+
    (canParticipate?'<button class="action-link" data-action="group-add-comment" data-id="'+esc(post.id)+'" data-group-id="'+esc(groupId)+'">Reply</button><button class="action-link" data-action="group-report" data-id="'+esc(post.id)+'" data-group-id="'+esc(groupId)+'">Report post</button>':'')+
    (moderator?'<button class="action-link danger-link" data-action="group-post-remove" data-id="'+esc(post.id)+'" data-group-id="'+esc(groupId)+'">Remove post</button>':'')+
    '</div></article>';
  }).join('');
  const memberHtml=members.map(member=>
   '<div class="team-row"><div class="avatar">'+initials(member.fullName)+'</div><div class="row-main"><strong>'+esc(member.fullName)+'</strong></div><span class="tag">'+esc(member.membershipRole)+'</span></div>'
  ).join('');
  const owner=group.memberRole==='OWNER';
  const moderationButton=moderator?'<button class="btn btn-outline" style="margin-top:12px;width:100%" data-action="group-moderation" data-id="'+esc(groupId)+'">Moderation queue</button>':'';
  modal('<div class="modal-head"><div><h2>'+esc(group.name)+'</h2><span class="small muted">'+esc(group.description||'')+'</span></div><button class="close-btn" onclick="closeModal()">×</button></div>'+
   '<div class="group-thread"><div class="group-thread-main">'+
   (canParticipate?'<div class="field"><label>Start a discussion</label><textarea id="groupPostContent" maxlength="4000" placeholder="Share a question, idea or study update..."></textarea></div><div class="field"><label>Attach files (optional)</label><input id="groupPostFiles" type="file" multiple accept=".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.png,.jpg,.jpeg,.txt,.zip"><span class="hint">PDF, Office files, PNG/JPG, text or ZIP · up to 10 MB per file.</span></div><div class="form-actions"><button class="btn btn-primary" onclick="submitGroupPost(\''+esc(groupId)+'\')">Publish post</button></div>':'<div class="notice-box">Moderator view: review discussions and member reports. Join this group to post or reply.')+'</div>'+
   (postHtml||'<div class="empty-state">No posts yet. Start the first discussion.</div>')+'</div><aside class="group-thread-side"><span class="tag green">'+group.memberCount+' members</span><h3>Members</h3>'+memberHtml+
   (group.inviteCode?'<div class="notice-box" style="margin-top:12px">Invite code: <strong>'+esc(group.inviteCode)+'</strong></div>':'')+
   moderationButton+
   (owner?'<button class="btn btn-outline" style="margin-top:12px;width:100%" data-action="group-delete" data-id="'+esc(groupId)+'">Delete group</button>':(group.memberRole==='MEMBER'?'<button class="btn btn-outline" style="margin-top:12px;width:100%" data-action="group-leave" data-id="'+esc(groupId)+'">Leave group</button>':''))+
   '</aside></div>');
 }catch(err){toast(err.message)}
}
window.submitGroupPost=async function(groupId){
 const content=getVal('groupPostContent');
 const input=document.getElementById('groupPostFiles');
 const files=input&&input.files?Array.from(input.files):[];
 if(!content)return toast('Write a post first.');
 if(files.length>5)return toast('A discussion post can contain up to five attachments.');
 for(const file of files){
  if(file.size<=0||file.size>10*1024*1024)return toast('Each attachment must be between 1 byte and 10 MB.');
  if(!studyGroupAttachmentMime(file))return toast('One or more selected file types are not supported.');
 }
 try{
  const post=await window.CampusSphereAuth.createStudyGroupPost(groupId,content);
  const userId=window.CampusSphereAuth.userId();
  const failures=[];
  for(const file of files){
   const id=(window.crypto&&window.crypto.randomUUID)?window.crypto.randomUUID():('xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g,function(ch){const r=Math.random()*16|0;return(ch==='x'?r:(r&3|8)).toString(16)}));
   const fileName=studyGroupSafeFileName(file.name);
   const mimeType=studyGroupAttachmentMime(file);
   const path=groupId+'/'+post.id+'/'+userId+'/'+id+'/'+fileName;
   let uploaded=false;
   try{
    await window.CampusSphereAuth.uploadStudyGroupAttachmentObject(path,file,mimeType);
    uploaded=true;
    await window.CampusSphereAuth.createStudyGroupAttachment(groupId,post.id,{
     id:id,fileName:fileName,mimeType:mimeType,sizeBytes:file.size,storagePath:path
    });
   }catch(error){
    if(uploaded){try{await window.CampusSphereAuth.removeStudyGroupAttachmentObject(path)}catch(cleanupError){/* Keep the failed object private; report the original upload error. */}}
    failures.push(file.name+': '+(error.message||'upload failed'));
   }
  }
  closeModal();
  await openStudyGroup(groupId);
  if(failures.length)toast('Post published. Some attachments failed: '+failures.join('; '));
  else toast(files.length?'Post and attachments published.':'Post published.');
 }catch(err){toast(err.message)}
};
function showGroupReportModal(groupId,postId,commentId){
 modal('<div class="modal-head"><h2>Report content</h2><button class="close-btn" onclick="closeModal()">×</button></div>'+
  '<p class="muted small">Reports are visible only to the group owner and authorised batch moderators.</p>'+
  '<div class="field"><label>Reason</label><select id="groupReportReason"><option value="SPAM">Spam</option><option value="HARASSMENT">Harassment</option><option value="INAPPROPRIATE">Inappropriate content</option><option value="MISINFORMATION">Misinformation</option><option value="OTHER">Other</option></select></div>'+
  '<div class="field"><label>Details (optional)</label><textarea id="groupReportDetails" maxlength="1000" placeholder="Explain the concern."></textarea></div>'+
  '<div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="submitStudyGroupReport(\''+esc(groupId)+'\',\''+esc(postId)+'\',\''+(commentId?esc(commentId):'')+'\')">Submit report</button></div>');
}
window.submitStudyGroupReport=async function(groupId,postId,commentId){
 try{
  await window.CampusSphereAuth.reportStudyGroupContent(groupId,postId,{
   commentId:commentId||null,reason:getVal('groupReportReason'),details:getVal('groupReportDetails')
  });
  closeModal();
  toast('Report submitted to the group moderators.');
 }catch(err){toast(err.message)}
};
async function openStudyGroupModeration(groupId){
 try{
  const reports=await window.CampusSphereAuth.listStudyGroupReports(groupId);
  const rows=(reports||[]).map(report=>{
   const actions=report.status==='OPEN'
    ?'<div class="form-actions"><button class="btn btn-outline" data-action="group-report-dismiss" data-id="'+esc(report.id)+'" data-group-id="'+esc(groupId)+'">Dismiss report</button><button class="btn btn-danger" data-action="group-report-remove" data-id="'+esc(report.id)+'" data-group-id="'+esc(groupId)+'">Remove content</button></div>'
    :'';
   return '<div class="moderation-item"><div class="panel-head"><strong>'+esc(report.reason)+'</strong><span class="tag '+(report.status==='OPEN'?'orange':'green')+'">'+esc(report.status)+'</span></div>'+
    '<p class="small muted">Reported by '+esc(report.reporterName||'member')+' · '+esc((report.createdAt||'').slice(0,16).replace('T',' '))+'</p>'+
    '<p>'+esc(report.contentExcerpt||'[Content unavailable]')+'</p>'+
    (report.details?'<p class="small muted">Report details: '+esc(report.details)+'</p>':'')+
    (report.resolutionNote?'<p class="small muted">Resolution: '+esc(report.resolutionNote)+'</p>':'')+actions+'</div>';
  }).join('');
  modal('<div class="modal-head"><div><h2>Moderation queue</h2><span class="small muted">Review member reports for this group.</span></div><button class="close-btn" onclick="closeModal()">×</button></div>'+
   (rows||'<div class="empty-state">No reports have been submitted.</div>'));
 }catch(err){toast(err.message)}
}
async function reviewStudyGroupReport(groupId,reportId,removeContent){
 try{
  if(removeContent){
   const reports=await window.CampusSphereAuth.listStudyGroupReports(groupId);
   const report=(reports||[]).find(item=>String(item.id)===String(reportId));
   if(!report)throw new Error('Report not found.');
   if(!report.commentId){
    const attachments=await window.CampusSphereAuth.listStudyGroupAttachments(groupId,report.postId);
    for(const attachment of attachments)await removeStudyGroupAttachmentObject(groupId,attachment);
   }
  }
  await window.CampusSphereAuth.decideStudyGroupReport(groupId,reportId,{
   status:removeContent?'RESOLVED':'DISMISSED',
   removeContent:!!removeContent,
   resolutionNote:removeContent?'Content removed after moderator review.':'Reviewed and dismissed by a moderator.'
  });
  await openStudyGroupModeration(groupId);
  if(removeContent)toast('Reported content removed.');
 }catch(err){toast(err.message)}
}
async function downloadStudyGroupAttachment(path,fileName){
 try{
  const blob=await window.CampusSphereAuth.downloadStudyGroupAttachmentFile(path);
  const url=URL.createObjectURL(blob),link=document.createElement('a');
  link.href=url;link.download=fileName||'study-group-attachment';
  document.body.appendChild(link);link.click();link.remove();
  window.setTimeout(function(){URL.revokeObjectURL(url)},30000);
 }catch(err){toast(err.message||'The attachment could not be downloaded.')}
}
async function deleteStudyGroupAttachment(groupId,attachmentId,path){
 if(!confirm('Remove this attachment from the discussion?'))return;
 try{
  await window.CampusSphereAuth.removeStudyGroupAttachmentObject(path);
  await window.CampusSphereAuth.deleteStudyGroupAttachment(groupId,attachmentId);
  await openStudyGroup(groupId);
  toast('Attachment removed.');
 }catch(err){toast(err.message)}
}
async function removeStudyGroupPost(groupId,postId){
 if(!confirm('Remove this post and hide its replies and attachments?'))return;
 try{
  const attachments=await window.CampusSphereAuth.listStudyGroupAttachments(groupId,postId);
  for(const attachment of attachments)await removeStudyGroupAttachmentObject(groupId,attachment);
  await window.CampusSphereAuth.removeStudyGroupPost(groupId,postId);
  await openStudyGroup(groupId);
  toast('Post removed.');
 }catch(err){toast(err.message)}
}
async function removeStudyGroupComment(groupId,postId,commentId){
 if(!confirm('Remove this reply?'))return;
 try{
  await window.CampusSphereAuth.removeStudyGroupComment(groupId,postId,commentId);
  await openStudyGroup(groupId);
  toast('Reply removed.');
 }catch(err){toast(err.message)}
}

function showGroupCommentModal(groupId,postId){
 modal('<div class="modal-head"><h2>Reply to discussion</h2><button class="close-btn" onclick="closeModal()">×</button></div>'+
  '<div class="field"><label>Comment</label><textarea id="groupCommentBody" maxlength="2000" placeholder="Add a helpful reply..."></textarea></div>'+
  '<div class="form-actions"><button class="btn btn-outline" onclick="closeModal()">Cancel</button><button class="btn btn-primary" onclick="submitGroupComment(\''+esc(groupId)+'\',\''+esc(postId)+'\')">Post reply</button></div>');
}
window.submitGroupComment=async function(groupId,postId){
 const body=getVal('groupCommentBody');
 if(!body)return toast('Write a reply first.');
 try{
  await window.CampusSphereAuth.createStudyGroupComment(groupId,postId,body);
  await openStudyGroup(groupId);
 }catch(err){toast(err.message)}
};
async function leaveStudyGroup(groupId){
 if(!confirm('Leave this study group?'))return;
 try{
  await window.CampusSphereAuth.leaveStudyGroup(groupId);
  await refreshLiveBatchData(data.activeBatchId);
  closeModal();
  renderPage('groups');
  toast('You left the group.');
 }catch(err){toast(err.message)}
}
async function deleteStudyGroup(groupId){
 if(!confirm('Delete this group and its discussions permanently?'))return;
 try{
  await window.CampusSphereAuth.deleteStudyGroup(groupId);
  await refreshLiveBatchData(data.activeBatchId);
  closeModal();
  renderPage('groups');
  toast('Study group deleted.');
 }catch(err){toast(err.message)}
}

window.addEventListener('campussphere:authenticated',async function(event){
 const profile=event.detail&&event.detail.profile;if(!profile)return;
 data.profile=profile;
 data.name=profile.fullName||data.name;data.studentId=profile.studentId||data.studentId;data.department=profile.department||data.department;data.semester=profile.semester||data.semester;
 const role=String(profile.role||'STUDENT').toUpperCase();data.role=(role==='PLATFORM_ADMIN'||role==='DEPARTMENT_ADMIN')?'admin':'student';
 if(window.CampusSphereAuth?.isLive()){
  try{
   const results=await Promise.all([window.CampusSphereAuth.listNotes(),window.CampusSphereAuth.listTasks()]);
   data.notes=results[0].map(n=>({id:n.id,title:n.title,course:n.courseCode,body:n.body,updated:n.updatedAt?n.updatedAt.slice(0,10):'Recently',sourceMaterialId:n.sourceMaterialId||null}));
   data.tasks=results[1].map(t=>({id:t.id,title:t.title,course:t.courseCode,due:t.dueDate||'No deadline',priority:t.priority,done:t.done}));
   data.files=[];data.events=[];data.savedMaterials=[];
   await refreshLiveBatchData(data.activeBatchId);
   persist();
  }catch(err){toast('Signed in, but workspace data could not be loaded: '+err.message)}
 }
 updateRoleUI();nav('dashboard');
});
window.addEventListener('campussphere:workspace-notes-updated',async function(){
 if(!window.CampusSphereAuth?.isLive())return;
 try{
  const notes=await window.CampusSphereAuth.listNotes();
  data.notes=notes.map(n=>({id:n.id,title:n.title,course:n.courseCode,body:n.body,updated:n.updatedAt?n.updatedAt.slice(0,10):'Recently',sourceMaterialId:n.sourceMaterialId||null}));
  persist();
  if(location.hash==='#notes')renderPage('notes');
 }catch(err){toast('The saved resource was created, but My Notes could not refresh: '+err.message)}
});
window.addEventListener('hashchange',renderCurrent);
// Bind sidebar and other data-page buttons, using delegation above.
updateRoleUI();renderCurrent();
