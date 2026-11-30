// C5-2: base vs new, cases and outcomes per tool, from the verify-all evidence folders listed in base/*.log and new/*.log.
import {readFileSync,readdirSync,existsSync} from 'node:fs';
const T='C:/Users/gesucca/AppData/Local/Temp/c52';
const ev=(label,n)=>{const l=readFileSync(`${T}/${label}/${n}.log`,'utf8');const m=/evidence \(temporary, not tracked\): (.*)/.exec(l);return m[1].trim().replace(/\\/g,'/');};
const json=(d,f)=>JSON.parse(readFileSync(`${d}/${f}`,'utf8'));
const out={};
for(const label of ['base','new']){
 const o=out[label]={};
 // public: steps logged in the JSON
 const pd=ev(label,'public');
 for(const m of ['1366x768','844x390']){const j=json(pd,`public-${m}.json`);o[`public ${m}`]={ok:j.ok??null,failure:(j.failure??'').split('\n')[0].slice(0,80),steps:Object.keys(j.steps??j.checks??{}),rules:j.steps?.rules?{headings:j.steps.rules.headings,headingsEqual:j.steps.rules.headingsEqual,index:j.steps.rules.index?.length,tablesEqual:j.steps.rules.tablesEqual}:null};}
 const vd=ev(label,'verify');
 for(const m of ['750x292','844x390']){const j=json(vd,`verify-${m}.json`),c=j.checks.c2a;o[`verify ${m}`]={checks:Object.keys(j.checks),turnsChecked:c.turnsChecked,cardsChecked:c.cardsChecked,status:c.status&&{chip:c.status.chip.slice(0,40),chips:c.status.chips,index:c.status.index,tapOpens:c.status.tapOpens},unreachable:c.statusUnreachable??null,limit:j.checks.statusLimit??null,want:j.want,games:j.games.length,errors:j.errors.length};}
 for(const n of ['layout','resize1','resize2','resize3','resize4','resize5']){const j=json(ev(label,n),'layout-1366x768.json');o[n]={ok:j.ok,scenarios:Object.fromEntries(Object.entries(j.scenarios).map(([k,v])=>[k,{keys:Object.keys(v).sort().join(','),steps:v.steps?.length,turns:v.turns?.length,restarts:v.restarts??null,playedAfter:v.playedAfter??undefined}])),problems:j.problems.length,errors:j.errors.length};}
}
console.log(JSON.stringify(out,null,1));
