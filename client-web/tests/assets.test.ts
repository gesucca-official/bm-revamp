import {test} from 'node:test';
import assert from 'node:assert/strict';
import {createHash} from 'node:crypto';
import {existsSync,readdirSync,readFileSync,statSync} from 'node:fs';
import {fileURLToPath} from 'node:url';

// C4-3, rule 10 of the C4 plan: no asset without provenance and licence. Every file distributed from public/ is in the inventory of
// docs/design/client-c4/assets/ with the same SHA-256; no font is distributed and the only families named are Impact and Arial.
const root=fileURLToPath(new URL('..',import.meta.url));
const read=(p:string)=>readFileSync(`${root}${p}`,'utf8');
type FontEntry={file:string;family:string;license:string;licenseFile:string;licenseSha256:string;sha256:string;upstreamSha256:string};
const inventory=JSON.parse(readFileSync(`${root}../docs/design/client-c4/assets/inventory.json`,'utf8')) as {thirdParty:boolean;files:Record<string,unknown>[];fonts:{distributed:string[];files:FontEntry[]}};
// CA-0g G2: the career assets (DC9 (4), DC11 (4)) have their own inventory, written by tools/career-assets.mjs.
type CareerFile={file:string;kind:string;source:string;sourceSha256:string;width:number;height:number;bytes:number;decodedBytes:number;sha256:string;license:string;author:string;modifications:string;portrait?:string};
const careerInventory=JSON.parse(readFileSync(`${root}career-assets/inventory.json`,'utf8')) as {files:CareerFile[];fonts:{file:string;licenseFile:string;sha256:string;licenseSha256:string}[];
 careers:Record<string,{package:string;nodes:Record<string,string[]>;board:string[];inheritsScene:string[];mesh:Record<string,{contexts:number;textures:number}>}>;
 sizes:{portraitCanvases:number;uploadRows:number;meshBufferBytes:number};
 mouths:Record<string,{x:number;y:number;alignment:number}|{fallback:string;alignment:number|null}>};
const careerShas=new Set([...careerInventory.files,...careerInventory.fonts].map(e=>e.sha256));
const sha=(path:string)=>createHash('sha256').update(readFileSync(path)).digest('hex');
const walk=(dir:string,base=dir):string[]=>readdirSync(dir).flatMap(n=>{const p=`${dir}/${n}`;return statSync(p).isDirectory()?walk(p,base):[p.slice(base.length+1)];});

const FIELDS=['file','kind','author','url','version','license','modifications','destination','sha256'];
/** What is wrong between the inventory and the files found (path relative to public/ -> SHA-256). Pure, so the test can prove it fails. */
function inventoryProblems(entries:Record<string,unknown>[],found:Record<string,string>):string[]{
 const out:string[]=[],listed=new Set<string>();
 for(const e of entries){
  for(const f of FIELDS)if(typeof e[f]!=='string'||!(e[f] as string).trim())out.push(`${e.file??'?'}: missing field «${f}»`);
  const file=String(e.file);if(listed.has(file))out.push(`${file}: listed twice`);listed.add(file);
  if(!(file in found))out.push(`${file}: in the inventory but not in public/`);
  else if(found[file]!==e.sha256)out.push(`${file}: SHA-256 ${found[file]} differs from the inventory ${e.sha256}`);
 }
 for(const f of Object.keys(found))if(!listed.has(f))out.push(`${f}: distributed but not in the inventory`);
 return out;
}

test('C4 rule 10: every file of public/ is in the inventory with the same SHA-256, and no entry is without a file',()=>{
 const dir=`${root}public`,found=Object.fromEntries(walk(dir).map(f=>[f,sha(`${dir}/${f}`)]));
 assert.ok(Object.keys(found).length>0,'public/ is empty: the test would pass on nothing');
 assert.deepEqual(inventoryProblems(inventory.files,found),[]);
});

test('C4 rule 10: a file not in the inventory, a different SHA-256, a missing field and an orphan entry are each reported',()=>{
 const entry={file:'art/a.webp',kind:'image',author:'x',url:'none',version:'d',license:'l',modifications:'m',destination:'d',sha256:'aa'};
 assert.deepEqual(inventoryProblems([entry],{'art/a.webp':'aa'}),[]);
 assert.match(inventoryProblems([entry],{'art/a.webp':'aa','art/b.webp':'bb'}).join(),/art\/b\.webp: distributed but not in the inventory/);
 assert.match(inventoryProblems([entry],{'art/a.webp':'cc'}).join(),/differs from the inventory/);
 assert.match(inventoryProblems([{...entry,license:''}],{'art/a.webp':'aa'}).join(),/missing field «license»/);
 assert.match(inventoryProblems([entry],{}).join(),/not in public/);
});

test('C4 rule 10: the built files that are not code (dist/, when built) are the registered ones',()=>{
 const dir=`${root}dist`;if(!existsSync(dir))return;
 // With the careers switch on, dist also has the career assets: they are registered in the careers inventory (same SHA-256).
 const files=walk(dir).filter(f=>f!=='index.html'&&!/^assets\/[^/]+\.(js|css)$/.test(f)&&!careerShas.has(sha(`${dir}/${f}`)));
 assert.deepEqual(inventoryProblems(inventory.files,Object.fromEntries(files.map(f=>[f,sha(`${dir}/${f}`)]))),[]);
});

/**
 * DC11 (5) of the CA-0 plan, a client rule that replaces the plain ban of C4-3: a distributed font is allowed only if it is SIL OFL, the
 * original file unchanged (no subsets: reserved font names), listed in the inventory with licence and hash, with its OFL.txt beside it.
 * `found`: font files of the client tree and their SHA-256; `licences`: licence files with SHA-256 and text. Pure, so the test can prove it fails.
 */
function fontProblems(entries:FontEntry[],found:Record<string,string>,licences:Record<string,{sha:string;text:string}>):string[]{
 const out:string[]=[];
 for(const [file,hash] of Object.entries(found)){
  const e=entries.find(x=>x.file===file);
  if(!e){out.push(`${file}: font not in the inventory`);continue;}
  if(!/^SIL Open Font License/.test(e.license))out.push(`${file}: licence «${e.license}» is not OFL`);
  if(hash!==e.sha256)out.push(`${file}: SHA-256 ${hash} differs from the inventory`);
  if(e.sha256!==e.upstreamSha256)out.push(`${file}: not the original file (subset or modified)`);
  const l=licences[e.licenseFile];
  if(!l)out.push(`${file}: licence file ${e.licenseFile} missing`);
  else{if(l.sha!==e.licenseSha256)out.push(`${e.licenseFile}: SHA-256 differs from the inventory`);
   if(!/SIL Open Font License, Version 1\.1/.test(l.text))out.push(`${e.licenseFile}: not the OFL 1.1 text`);}
 }
 for(const e of entries)if(!(e.file in found))out.push(`${e.file}: in the inventory but not in the client`);
 return out;
}
const FONT=/\.(ttf|otf|woff2?|eot)$/i;

test('DC11 (5): every font of the client is OFL, original, in the inventory with licence and hash; the normal build distributes none',()=>{
 assert.deepEqual(inventory.fonts.distributed,[],'the normal build has no font');
 const tree=[...walk(`${root}public`).map(f=>`public/${f}`),...walk(`${root}src`).map(f=>`src/${f}`),...walk(`${root}career-assets`).map(f=>`career-assets/${f}`)];
 assert.deepEqual(tree.filter(f=>FONT.test(f)&&!f.startsWith('career-assets/')),[],'fonts only in career-assets/, outside public/ and src/');
 const found=Object.fromEntries(tree.filter(f=>FONT.test(f)).map(f=>[`client-web/${f}`,sha(`${root}${f}`)]));
 assert.ok(Object.keys(found).length>0,'the career fonts are there: the test would pass on nothing');
 const licences=Object.fromEntries(inventory.fonts.files.filter(e=>existsSync(`${root}../${e.licenseFile}`))
  .map(e=>[e.licenseFile,{sha:sha(`${root}../${e.licenseFile}`),text:read(`../${e.licenseFile}`)}]));
 assert.deepEqual(fontProblems(inventory.fonts.files,found,licences),[]);
 // The same fonts with the same hashes in the careers inventory written by the generator.
 assert.deepEqual(careerInventory.fonts.map(f=>[`client-web/career-assets/${f.file}`,f.sha256,f.licenseSha256]),
  inventory.fonts.files.map(f=>[f.file,f.sha256,f.licenseSha256]));
});

test('DC11 (5): a font not listed, changed, a subset, not OFL or without licence is reported',()=>{
 const e:FontEntry={file:'f.ttf',family:'F',license:'SIL Open Font License 1.1',licenseFile:'OFL.txt',licenseSha256:'l',sha256:'a',upstreamSha256:'a'};
 const ofl={'OFL.txt':{sha:'l',text:'SIL Open Font License, Version 1.1'}};
 assert.deepEqual(fontProblems([e],{'f.ttf':'a'},ofl),[]);
 assert.match(fontProblems([e],{'f.ttf':'a','g.woff2':'b'},ofl).join(),/g\.woff2: font not in the inventory/);
 assert.match(fontProblems([e],{'f.ttf':'b'},ofl).join(),/differs from the inventory/);
 assert.match(fontProblems([{...e,sha256:'s',upstreamSha256:'a'}],{'f.ttf':'s'},ofl).join(),/not the original file/);
 assert.match(fontProblems([{...e,license:'Proprietary'}],{'f.ttf':'a'},ofl).join(),/is not OFL/);
 assert.match(fontProblems([e],{'f.ttf':'a'},{}).join(),/licence file OFL\.txt missing/);
 assert.match(fontProblems([e],{'f.ttf':'a'},{'OFL.txt':{sha:'l',text:'other'}}).join(),/not the OFL 1\.1 text/);
 assert.match(fontProblems([e],{},ofl).join(),/not in the client/);
});

test('C4-3 (D4), DC11 (5): no @font-face, import or remote origin in the shell styles; the career styles load only inventory fonts, locally',()=>{
 for(const f of ['src/style.css','index.html']){const text=read(f);
  assert.doesNotMatch(text,/@font-face|@import/,`${f}: font-face or import`);
  assert.doesNotMatch(text,/(?:src|href|url\()\s*=?\s*["']?https?:\/\//i,`${f}: a remote origin`);}
 const listed=new Set(inventory.fonts.files.map(e=>e.file));
 let faces=0;
 for(const f of readdirSync(`${root}src/career`).filter(f=>f.endsWith('.css'))){const text=read(`src/career/${f}`);
  assert.doesNotMatch(text,/@import|https?:\/\//i,`src/career/${f}: import or remote origin`);
  for(const m of text.matchAll(/url\(\s*['"]?([^'")]+)['"]?\s*\)/g)){
   if(!FONT.test(m[1]))continue;faces++;
   const file=new URL(m[1],'file:///r/client-web/src/career/x.css').pathname.replace(/^\/r\//,'');
   assert.ok(listed.has(file),`src/career/${f}: ${m[1]} is not an inventory font`);}}
 assert.ok(faces>0,'the scene loads Russo One');
});

test('DC11 (5): the career styles and scene name only the inventory fonts, the system families of the client and the generic ones',()=>{
 const allowed=new Set([...inventory.fonts.files.map(e=>e.family.toLowerCase()),'impact','arial','arial narrow','sans-serif']),found=new Set<string>();
 const add=(list:string)=>{for(const n of list.split(','))found.add(n.trim().replace(/^['"]|['"]$/g,'').toLowerCase());};
 for(const f of readdirSync(`${root}src/career`)){const text=read(`src/career/${f}`);
  for(const m of text.matchAll(/font-family:\s*([^;}]+)/g))add(m[1]);
  for(const m of text.matchAll(/fontFamily:\s*['"]([^'"]+)['"]/g))add(m[1]);}
 assert.ok(found.has('russo one'),`found ${[...found]}`);
 assert.ok(found.has('league gothic') && found.has('caveat brush'), 'the board uses both inventoried typefaces');
 assert.deepEqual([...found].filter(n=>!allowed.has(n)),[]);
});

test('CA-0g G5: the board has its own reduced rasters and fits within the 32 MiB screen ceiling',async()=>{
 const {BOARD_RASTERS}=await import('../src/career/board-assets.ts');
 const files=new Map(careerInventory.files.map(file=>[file.file,file]));
 for(const [id,career] of Object.entries(careerInventory.careers)){
  assert.deepEqual(career.board,BOARD_RASTERS.map(raster=>raster.path),`${id}: board`);
  assert.ok(Object.values(career.nodes).flat().every(path=>!career.board.includes(path)),`${id}: separate sets of images`);
  let bytes=0;
  for(const raster of BOARD_RASTERS){
   const asset=files.get(raster.path)!;
   assert.equal(asset.kind,raster.kind);
   assert.deepEqual([asset.width,asset.height],[raster.size,raster.size],asset.file);
   assert.equal(asset.source,`docs/design/carriere/asset/${raster.path}`);
   bytes+=asset.decodedBytes;
  }
  assert.ok(bytes>0 && bytes<=32*1024*1024,`${id}: ${bytes} bytes of board rasters`);
 }
});

test('CA-0g G2: every file of career-assets/ is in its inventory with the same SHA-256, from an unchanged source, and nothing is listed by hand',async()=>{
 const dir=`${root}career-assets`,present=walk(dir).filter(f=>f!=='inventory.json').sort();
 const listed=[...careerInventory.files.map(f=>f.file),...careerInventory.fonts.flatMap(f=>[f.file,f.licenseFile])].sort();
 assert.deepEqual(present,listed,'files of the folder and of the inventory');
 for(const f of careerInventory.files){
  assert.equal(sha(`${dir}/${f.file}`),f.sha256,`${f.file}: SHA-256`);
  assert.equal(sha(`${root}../${f.source}`),f.sourceSha256,`${f.source}: the source changed (regenerate with CareerAssets)`);
  assert.equal(f.decodedBytes,f.width*f.height*4);
  for(const k of ['author','license','modifications'] as const)assert.ok(f[k].trim(),`${f.file}: ${k}`);
 }
 for(const f of careerInventory.fonts)assert.equal(sha(`${dir}/${f.licenseFile}`),f.licenseSha256,`${f.licenseFile}: SHA-256`);
 // The list comes from the packages and the cast through the same plan the scene uses.
 const {careerTextures}=await import('../src/career/plan.ts');
 const cast=JSON.parse(readFileSync(`${root}../tools/carriere/cast.json`,'utf8'));
 for(const [id,career] of Object.entries(careerInventory.careers)){
  const pkg=JSON.parse(readFileSync(`${root}../${career.package}`,'utf8'));
  const nodes=careerTextures(pkg.carriera,cast,(p:string)=>p.startsWith('bocche/')?listed.includes(`tutorial/${p}`):existsSync(`${root}../${cast.radiceAsset}/${p}`));
  assert.deepEqual(career.nodes,Object.fromEntries(Object.entries(nodes).map(([n,l])=>[n,l.map(x=>`tutorial/${x.path}`)])),`${id}: nodes`);
 }
});

test('CA-0g G2 (DC11 (4)): portraits 683x1024, backgrounds 1536x1024, sprites never enlarged; per-screen bound within 32 MiB',async()=>{
 // The canvases counted by the bound are the ones the scene may hold (plan.ts), not a number copied by hand.
 const {MAX_PORTRAIT_CANVASES}=await import('../src/career/plan.ts');
 assert.equal(careerInventory.sizes.portraitCanvases,MAX_PORTRAIT_CANVASES,'portrait canvases of the inventory = scene');
 for(const f of careerInventory.files){
  if(f.kind==='portrait')assert.deepEqual([f.width,f.height],[683,1024],f.file);
  if(f.kind==='background')assert.deepEqual([f.width,f.height],[1536,1024],f.file);
  if(f.kind==='sprite')assert.ok(f.height<=1024&&f.height>=256,`${f.file}: ${f.height}`);
 }
 const by=new Map(careerInventory.files.map(f=>[f.file,f.decodedBytes]));
 const canvases=careerInventory.sizes.portraitCanvases*Math.max(...careerInventory.files.filter(f=>f.kind==='portrait').map(f=>f.decodedBytes));
 for(const [id,career] of Object.entries(careerInventory.careers))for(const [node,list] of Object.entries(career.nodes)){
  assert.equal(career.inheritsScene.includes(node),false,`${id} ${node}: inherits the scene (the bound in Size counts it, this test does not)`);
  const total=list.reduce((t,f)=>t+by.get(f)!,0)+canvases;
  assert.ok(total<=32*1024*1024,`${id} ${node}: ${total} bytes of decoded textures`);
 }
});

test('CA-0g G4: cropped mouths and all simultaneous WebGL resources fit within 32 MiB per screen',async()=>{
 const {nodeMeshShape}=await import('../src/career/plan.ts');
 const {UPLOAD_ROWS,MESH_BUFFER_BYTES}=await import('../src/career/mesh.ts');
 assert.equal(careerInventory.sizes.uploadRows,UPLOAD_ROWS);
 assert.equal(careerInventory.sizes.meshBufferBytes,MESH_BUFFER_BYTES);
 const files=new Map(careerInventory.files.map(file=>[file.file,file]));
 const has=(path:string)=>files.has(`tutorial/${path}`);
 const cast=JSON.parse(readFileSync(`${root}../tools/carriere/cast.json`,'utf8'));
 const crops=careerInventory.files.filter(file=>file.kind==='mouth');
 assert.ok(crops.length>0,'the checks see generated mouth crops');
 for(const [path,mouth] of Object.entries(careerInventory.mouths)){
  if('fallback' in mouth){
   assert.ok(mouth.fallback.trim());
   assert.equal(has(path),false,`${path}: the rejected alternate is absent`);
   continue;
  }
  const file=files.get(`tutorial/${path}`)!;
  const portrait=files.get(file.portrait!)!;
  assert.ok(mouth.x>=0&&mouth.y>=0&&mouth.x+file.width<=portrait.width&&mouth.y+file.height<=portrait.height);
  assert.ok(file.width<portrait.width&&file.height<portrait.height&&mouth.alignment<=0.01,path);
 }
 for(const [id,career] of Object.entries(careerInventory.careers)){
  const pkg=JSON.parse(readFileSync(`${root}../${career.package}`,'utf8'));
  for(const [node,list] of Object.entries(career.nodes)){
   const shape=nodeMeshShape(pkg.carriera,cast,node,has);
   assert.deepEqual(career.mesh[node],shape,`${id} ${node}: inventory uses the stage's resource shape`);
   const assets=list.map(path=>files.get(path)!);
   const images=assets.reduce((sum,file)=>sum+file.decodedBytes,0);
   const patches=assets.filter(file=>file.kind==='mouth').sort((a,b)=>b.decodedBytes-a.decodedBytes);
   const patchTextures=patches.slice(0,shape.contexts).reduce((sum,file)=>sum+file.decodedBytes,0);
   const base=683*1024*4;
   const bytes=images+(shape.contexts?683*UPLOAD_ROWS*4:0)+base*(shape.textures+shape.contexts)+patchTextures+shape.contexts*MESH_BUFFER_BYTES;
   assert.ok(shape.contexts<=2&&bytes<=32*1024*1024,`${id} ${node}: ${bytes} bytes with WebGL`);
  }
 }
});

test('C4-3 (D4): the families named are Impact and Arial (Arial Narrow as the fallback of Impact), with the generic sans-serif',()=>{
 const allowed=new Set(['impact','arial','arial narrow','sans-serif']),found=new Set<string>();
 const add=(list:string)=>{for(const n of list.split(','))found.add(n.trim().replace(/^['"]|['"]$/g,'').toLowerCase());};
 const css=read('src/style.css');
 for(const m of css.matchAll(/font-family:\s*([^;}]+)/g))add(m[1]);
 for(const m of css.matchAll(/(?<![\w-])font:\s*([^;}]+)/g)){const sized=/\d(?:px|em|rem)(?:\/[\d.]+)?\s+(.+)$/.exec(m[1].trim());if(sized)add(sized[1]);}
 for(const f of readdirSync(`${root}src`).filter(f=>/\.tsx?$/.test(f)))for(const m of read(`src/${f}`).matchAll(/fontFamily:\s*['"]([^'"]+)['"]/g))add(m[1]);
 assert.ok(found.has('impact')&&found.has('arial'),`found ${[...found]}`);
 assert.deepEqual([...found].filter(n=>!allowed.has(n)),[]);
});

test('C4-3: an entry under a licence other than the project\'s own needs thirdParty true (and the credits page of the home); today none does',()=>{
 const foreign=inventory.files.filter(e=>!/^Diritti riservati del progetto/.test(String(e.license)));
 assert.equal(inventory.thirdParty,foreign.length>0,`thirdParty ${inventory.thirdParty}, entries under another licence: ${foreign.map(e=>e.file)}`);
});
