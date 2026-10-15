import fs from 'node:fs';
import path from 'node:path';
const base='app/src/main/java/com/example/languagelearning/feature';
const manifest=JSON.parse(fs.readFileSync('docs/design/v2-manifest.json','utf8')).imported;
const available=new Set(manifest.map(x=>x.route));
const calls=new Map();
const files=[];
function visit(dir){for(const f of fs.readdirSync(dir,{withFileTypes:true})){const p=path.join(dir,f.name);if(f.isDirectory())visit(p);else if(p.endsWith('.kt'))files.push(p);}}
visit(base);
for(const file of files.filter(f=>f.includes(`${path.sep}navigation${path.sep}`))){
 const code=fs.readFileSync(file,'utf8');
 for(const m of code.matchAll(/ScreenEntry\("([^"]+)"[^\n]*?\{ (\w+)\(it/g)){
  const list=calls.get(m[2])||[];list.push(m[1]);calls.set(m[2],list);
 }
}
function endAt(s,start,open,close){
 let count=0;
 for(let i=start;i<s.length;i++){
  if(s.startsWith('//',i)){i=s.indexOf('\n',i);if(i<0)return s.length;continue;}
  if(s.startsWith('/*',i)){i=s.indexOf('*/',i+2)+1;continue;}
  if(s[i]==='"'||s[i]==="'") {const quote=s[i];for(i++;i<s.length;i++){if(s[i]==='\\'){i++;continue;}if(s[i]===quote)break;}continue;}
  if(s[i]===open)count++;else if(s[i]===close&&--count===0)return i;
 }
 throw Error('Unbalanced Kotlin source');
}
export function replaceBody(code,name,body){
 const at=code.indexOf(`fun ${name}(`);if(at<0)throw Error(`No function ${name}`);
 const paren=code.indexOf('(',at);const end=endAt(code,paren,'(',')');const begin=code.indexOf('{',end);const finish=endAt(code,begin,'{','}');
 return code.slice(0,begin+1)+'\n'+body+'\n'+code.slice(finish);
}
const expressions={
 HomeScreen:'if (ielts) "HOME-02" else "HOME-01"',
 MyCoursesScreen:'if (ielts) "COURSE-06" else "COURSE-04"',
 FlashcardScreen:'if (state == FlashcardFace.Front) "REVIEW-02" else "REVIEW-03"',
 EnglishFlashcardScreen:'if (state == EnglishFlashcardFace.Front) "REVIEW-06" else "REVIEW-08"',
 LookupHomeScreen:'if (state == LookupLanguage.Chinese) "LOOKUP-01" else "LOOKUP-11"',
 CardAddedScreen:'if (state == AddedCardLanguage.Chinese) "LOOKUP-09" else "LOOKUP-13"',
 SearchHistoryScreen:'if (state == SearchHistoryState.Available) "LOOKUP-08" else "LOOKUP-HISTORY-EMPTY"',
 ListeningQuestionScreen:'if (state == ListeningAnswerState.Unselected) "LESSON-03" else "LESSON-04"',
 RequestErrorScreen:'if (state == FailedRequest.Load) "STATE-03" else "STATE-05"',
 ConflictScreen:'if (state == ConflictTarget.Card) "STATE-06" else "STATE-07"',
 ConversationScreen:'when (state) { ConversationState.Chinese -> "CHAT-02"; ConversationState.English -> "CHAT-03"; ConversationState.Responding -> "CHAT-04"; ConversationState.SendError -> "CHAT-05" }',
 RecordingScreen:'if (state == RecordingState.Recording) "PRACTICE-05" else "PRACTICE-14"',
 RecordingUploadScreen:'if (state == RecordingUploadState.Uploading) "TEST-07" else "TEST-12"',
 TestResultScreen:'if (state == TestResultState.Pending) "TEST-09" else "TEST-13"',
 PausePlanScreen:'if (state == PausePlanState.Confirmation) "PLAN-08" else "PLAN-09"',
};
const skip=new Set(['LoginScreen','RegisterScreen','VerifyEmailScreen','ResetPasswordScreen','WritingPracticeScreen',
 'ProfileHomeScreen','EditProfileScreen','NotificationsScreen','NotificationPermissionScreen','DeviceDataScreen','AppearanceScreen','SignOutScreen','ClearLocalDataScreen','ConversationScreen','ChatHomeScreen']);
let changed=0;
for(const file of files.filter(f=>f.includes(`${path.sep}screens${path.sep}`))){
 let code=fs.readFileSync(file,'utf8');let updated=false;
 for(const [name,routes]of calls){
  if(skip.has(name)||!code.includes(`fun ${name}(`)||!routes.every(r=>available.has(r)))continue;
  const expr=expressions[name]||(routes.length===1?JSON.stringify(routes[0]):null);if(!expr)continue;
  code=replaceBody(code,name,`    V2Screen(${expr}, actions)`);updated=true;
 }
 if(updated){if(!code.includes('import com.example.languagelearning.core.ui.v2.V2Screen'))code=code.replace(/(package [^\n]+\n)/,'$1\nimport com.example.languagelearning.core.ui.v2.V2Screen\n');fs.writeFileSync(file,code);changed++;}
}
console.log(`Migrated ${changed} feature files to the V2 components.`);
