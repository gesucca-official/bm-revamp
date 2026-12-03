// SB-33m heap probe: the FFA «two» scenario of verify-ffa.mjs (A and B human plus three computers) with the JS heap after a forced
// GC at every turn A or B sees, the frame time per turn and, on request, heap snapshots. Derived from the SB-33s probe
// (docs/reports/set-base/sb-33s/make-probe.mjs.txt): verify-ffa.mjs itself is never changed; a patched copy is written next to it
// for the run and removed afterwards. Measurement only: no assertion, wait or timeout of the tool changes, and nothing reads
// `__bm.state.stats` (the tool reads its projection without `stats`, the probe reads only through it).
// Same prerequisites as VerifyFfa: port 8080 free, the client served on BM_CLIENT (default http://127.0.0.1:4320), the jar built.
// Env: BM_VIEWPORT (default 1366x768), PROBE_OUT (evidence dir, default %TEMP%/bm-heap-probe), PROBE_TREE (tree whose
// client-web/tools/verify-ffa.mjs is patched, default this repository), PROBE_SNAP=2,6 (heap snapshots of A and B at those turns, while still playing),
// PROBE_FROM=3 and PROBE_MAX_MB=5 (threshold: mean growth of the heap after GC per turn from PROBE_FROM to the last turn seen),
// PROBE_MIN_TURNS=10 (fewer turns seen: INCONCLUSIVE).
// Exit code: 0 within the threshold, 1 over it or the tool failed, 3 INCONCLUSIVE (the game ended before PROBE_MIN_TURNS).
import {readFileSync,writeFileSync,rmSync,mkdirSync} from 'node:fs';
import {join,resolve} from 'node:path';
import {tmpdir} from 'node:os';
import {spawnSync} from 'node:child_process';

const tree=resolve(process.env.PROBE_TREE??join(import.meta.dirname,'../..'));
const tools=join(tree,'client-web/tools');
const outDir=resolve(process.env.PROBE_OUT??join(tmpdir(),'bm-heap-probe'));mkdirSync(outDir,{recursive:true});
const from=Number(process.env.PROBE_FROM??3),maxMB=Number(process.env.PROBE_MAX_MB??5),minTurns=Number(process.env.PROBE_MIN_TURNS??10);

let s=readFileSync(join(tools,'verify-ffa.mjs'),'utf8');
const rep=(a,b)=>{const n=s.split(a).length-1;if(n!==1)throw new Error(`heap-probe: patch matched ${n} times: ${a.slice(0,80)}`);s=s.replace(a,()=>b);};

// 1. per page: frame intervals in the page, a CDP session, and a hook on the tool's own state reads (the projection without stats)
rep(` p.wait=async(pred,`,` await PROBE.attach(p);
 p.wait=async(pred,`);

// 2. the recorder: at the first read of a new turn, forced GC and heap used (not awaited by the tool), snapshots on request
rep(`const run=name=>!only||only.includes(name);`,
`const run=name=>!only||only.includes(name);
const PROBE={rows:[],snaps:(process.env.PROBE_SNAP??'').split(',').filter(Boolean).map(Number),pending:new Set(),
 async attach(p){
  await p.page.addInitScript(()=>{window.__probeFrames=[];let last=0;const f=t=>{if(last)window.__probeFrames.push(t-last);last=t;requestAnimationFrame(f);};requestAnimationFrame(f);});
  p.cdp=await p.context.newCDPSession(p.page);await p.cdp.send('Performance.enable');p.lastTurn=null;p.busy=Promise.resolve();
  const read=p.state;
  p.state=async()=>{const st=await read();if(st&&st.turn!==p.lastTurn){p.lastTurn=st.turn;const turn=st.turn,eliminated=!!st.eliminated,over=!!st.over;
   const job=p.busy=p.busy.then(()=>PROBE.measure(p,turn,eliminated,over)).catch(e=>PROBE.rows.push({player:p.name,turn,error:String(e.message??e).slice(0,200)}));
   PROBE.pending.add(job);job.finally(()=>PROBE.pending.delete(job));}
   return st;};
 },
 async measure(p,turn,eliminated,over){
  const t0=Date.now();
  const frames=await p.page.evaluate(()=>{const f=window.__probeFrames;window.__probeFrames=[];return f;}).catch(()=>[]);
  await p.cdp.send('HeapProfiler.collectGarbage');
  const m=Object.fromEntries((await p.cdp.send('Performance.getMetrics')).metrics.map(x=>[x.name,x.value]));
  const q=(a,k)=>{if(!a.length)return null;const b=[...a].sort((x,y)=>x-y);return Math.round(b[Math.min(b.length-1,Math.floor(k*b.length))]*10)/10;};
  const row={player:p.name,turn,at:Date.now(),eliminated,over,heapAfterGcMB:Math.round((m.JSHeapUsedSize??0)/1048576*10)/10,heapTotalMB:Math.round((m.JSHeapTotalSize??0)/1048576*10)/10,
   frames:frames.length,frameP50:q(frames,.5),frameP95:q(frames,.95),gcMs:Date.now()-t0};
  if(PROBE.snaps.includes(turn)&&!eliminated){const ts=Date.now();row.snapshot=await PROBE.snapshot(p,\`heap-\${p.name}-T\${turn}\${tag}.heapsnapshot\`);row.snapshotMs=Date.now()-ts;}
  PROBE.rows.push(row);console.log('HEAP',JSON.stringify(row));
 },
 async snapshot(p,name){
  const {createWriteStream}=await import('node:fs');const file=\`\${process.env.PROBE_OUT_DIR}/\${name}\`,ws=createWriteStream(file);
  const on=e=>ws.write(e.chunk);p.cdp.on('HeapProfiler.addHeapSnapshotChunk',on);
  await p.cdp.send('HeapProfiler.takeHeapSnapshot',{reportProgress:false,captureNumericValue:false});
  p.cdp.off('HeapProfiler.addHeapSnapshotChunk',on);await new Promise(r=>ws.end(r));return file;
 },
 async done(){while(PROBE.pending.size)await Promise.allSettled([...PROBE.pending]);return PROBE.rows;}};`);

// 3. rows saved with the evidence before the browser closes
rep(` await writeFile(\`\${out}/ffa\${tag}.json\`,JSON.stringify(evidence,null,1));`,
` evidence.heap=await PROBE.done().catch(e=>[{error:String(e)}]);
 await writeFile(\`\${out}/ffa\${tag}.json\`,JSON.stringify(evidence,null,1));`);

const copy=join(tools,`heap-probe-run-${process.pid}.mjs`);
writeFileSync(copy,s);
const [vw,vh]=(process.env.BM_VIEWPORT??'1366x768').split('x').map(Number),tag=`-${vw}x${vh}`;
let status;
try{
 status=spawnSync(process.execPath,[copy],{cwd:join(tree,'client-web'),stdio:'inherit',env:{...process.env,BM_SCENARIOS:'two',BM_OUT:outDir,PROBE_OUT_DIR:outDir}}).status;
}finally{rmSync(copy,{force:true});}

let evidence;try{evidence=JSON.parse(readFileSync(join(outDir,`ffa${tag}.json`),'utf8'));}catch{console.error('heap-probe: no evidence from the tool (exit',status,')');process.exit(1);}
const rows=(evidence.heap??[]).filter(r=>r.heapAfterGcMB!=null);
const per=name=>rows.filter(r=>r.player===name).sort((a,b)=>a.turn-b.turn);
const verdicts={};
for(const name of ['A','B']){
 const r=per(name),base=r.find(x=>x.turn>=from),last=r.at(-1);
 if(!base||!last||last.turn<minTurns){verdicts[name]={verdict:'INCONCLUSIVE',lastTurn:last?.turn??null};continue;}
 const growth=(last.heapAfterGcMB-base.heapAfterGcMB)/Math.max(1,last.turn-base.turn);
 verdicts[name]={verdict:growth<=maxMB?'OK':'OVER',from:base.turn,fromMB:base.heapAfterGcMB,lastTurn:last.turn,lastMB:last.heapAfterGcMB,growthMBPerTurn:Math.round(growth*10)/10};
}
const summary={viewport:`${vw}x${vh}`,toolOk:!!evidence.ok,toolFailure:evidence.failure?.slice(0,300)??null,threshold:{from,maxMBPerTurn:maxMB,minTurns},verdicts,rows};
writeFileSync(join(outDir,`heap${tag}.json`),JSON.stringify(summary));
console.log('HEAP-PROBE',JSON.stringify({viewport:summary.viewport,toolOk:summary.toolOk,verdicts}));
const v=Object.values(verdicts).map(x=>x.verdict);
process.exitCode=status!==0||!evidence.ok||v.includes('OVER')?1:v.every(x=>x==='OK')?0:v.includes('OK')?0:3;
