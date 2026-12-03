// Isolated copies only: never mutate server sources or protected expectations.
import {readFile,mkdtemp,writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join,resolve} from 'node:path';
import {pathToFileURL} from 'node:url';
import {spawnSync} from 'node:child_process';
const repo=resolve(import.meta.dirname,'../../../..');
const source=await readFile(join(repo,'client-web/src/refusals.ts'),'utf8');
const tests=await readFile(join(repo,'client-web/tests/refusals.test.ts'),'utf8');
const work=await mkdtemp(join(tmpdir(),'bm-sb33r-mutants-')),results=[];
const mutations=[
 ['M1','known resource reason missing',"'cant be cast with current resources':", "'removed resource reason':"],
 ['M2','unknown reason echoed',"return 'Mossa non accettata dal server';",'return reason;'],
 ['M3','unknown reason not logged',"console.warn('[illegalMove] Motivo sconosciuto:', reason);",''],
 ['M4','card template accepts a nonmatching suffix',' in the deck$',' in the deck'],
];
for(const [id,meaning,old,replacement] of mutations){
 if(!source.includes(old))throw new Error(`mutation not applied: ${id}`);
 const module=join(work,`${id}.ts`),test=join(work,`${id}.test.ts`);
 await writeFile(module,source.replace(old,replacement));
 await writeFile(test,tests.replace("'../src/refusals.ts'",JSON.stringify(pathToFileURL(module).href)).replace("new URL('../../server/src/main/', import.meta.url)",`new URL(${JSON.stringify(pathToFileURL(join(repo,'server/src/main/')).href)})`));
 const r=spawnSync(process.execPath,['--experimental-strip-types','--test',test],{encoding:'utf8',windowsHide:true});
 results.push({id,meaning,killed:r.status!==0,exit:r.status});
 await writeFile(join(work,`${id}.log`),r.stdout+r.stderr);
}
await writeFile(join(import.meta.dirname,'mutations.json'),JSON.stringify({work,results}));
console.log(JSON.stringify({work,results}));
if(results.some(r=>!r.killed))process.exitCode=1;
