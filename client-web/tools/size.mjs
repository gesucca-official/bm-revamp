import {readdir,readFile,mkdir,writeFile} from 'node:fs/promises';
import {gzipSync} from 'node:zlib';
import {createHash} from 'node:crypto';
import assert from 'node:assert/strict';
import {RASTER,imageSize} from './image-size.mjs';
const MB=1024*1024;
// Hard limits, owner decision (C2, O9): JS 500 KB gzip unchanged; total 4 MB gzip; atlas <= 2048x2048; decoded textures <= 64 MB. They do not move.
const LIMITS={js:500*1024,total:4*MB,atlasSide:2048,textureBytes:64*MB};
// Ceiling of C4 (D9, revised by the owner on 3 November 2026 and again by D197 (5) on 24 November 2026): decoded textures <= 48 MiB for the Set Base (it was 32 MiB), a check
// separate from the hard limits, kept for the room the set needs: two atlases of 8x8 cells of 256 px for its 126 cells (SB-31 F2). The hard limit of 64 MB above is unchanged,
// and so are the 256 px cells; with more sets only the atlases of the sets of the game will be loaded (D197 (5)).
// The ceilings first confirmed for JS (400 KB) and total (2.2 MB) are gone: the client is served locally, the hard limits above already stop an accidental blow-up,
// and download size was never the real cost; what matters on a phone is texture memory.
const CEILINGS={textureBytes:48*MB};
// Decoded size of a raster image is read from its header (WebP, PNG, JPEG, GIF, AVIF), RGBA at 4 bytes per pixel.
// CA-0g G2 (DC11 (4)): the career assets (client-web/career-assets/, recognised by the SHA-256 of their inventory) exist only in the build with
// the switch on; they are outside the normal build and its limits, which do not change. They are reported apart: download weight per career
// (only reported) and decoded textures per screen (a scene node), within 32 MiB.
const careerInventory=JSON.parse(await readFile('career-assets/inventory.json','utf8'));
const careerEntries=new Map([...careerInventory.files,...careerInventory.fonts].map(e=>[e.sha256,e]));
const files=[],textures=[],careerFiles=[];
async function walk(dir){for(const d of await readdir(dir,{withFileTypes:true})){const p=`${dir}/${d.name}`;if(d.isDirectory())await walk(p);else{const data=await readFile(p),sha256=createHash('sha256').update(data).digest('hex'),entry={file:p.slice(5),bytes:data.length,gzip:gzipSync(data,{level:9}).length,sha256};
 if(careerEntries.has(sha256)){
  const asset=careerEntries.get(sha256);
  if(asset.decodedBytes!==undefined){
   const {w,h}=imageSize(data,p);
   assert.deepEqual([w,h,w*h*4],[asset.width,asset.height,asset.decodedBytes],`Misure dell'inventario: ${asset.file}`);
  }
  careerFiles.push({...entry,asset:asset.file});
  continue;
 }
 if(RASTER.test(p)){const {w,h}=imageSize(data,p);textures.push({file:p.slice(5),width:w,height:h,decodedBytes:w*h*4});}files.push(entry);}}}
await walk('dist');files.sort((a,b)=>a.file.localeCompare(b.file));const js=files.filter(f=>f.file.endsWith('.js')).reduce((s,f)=>s+f.gzip,0),total=files.reduce((s,f)=>s+f.gzip,0);
const textureBytes=textures.reduce((t,x)=>t+x.decodedBytes,0),atlases=textures.filter(t=>t.file!=='art/table.webp');
const limitsPass=js<=LIMITS.js&&total<=LIMITS.total&&atlases.every(t=>t.width<=LIMITS.atlasSide&&t.height<=LIMITS.atlasSide)&&textureBytes<=LIMITS.textureBytes;
const used={js,total,textureBytes},ceilingStatus=Object.fromEntries(Object.entries(CEILINGS).map(([k,c])=>[k,{ceiling:c,used:used[k],margin:c-used[k],usedPercent:+(100*used[k]/c).toFixed(1),pass:used[k]<=c}]));
const ceilingsPass=Object.values(ceilingStatus).every(x=>x.pass);
const byType=Object.fromEntries(Object.entries(files.reduce((m,f)=>{const e=/\.([a-z0-9]+)$/i.exec(f.file)?.[1].toLowerCase()??'(none)';(m[e]??={files:0,bytes:0,gzip:0});m[e].files++;m[e].bytes+=f.bytes;m[e].gzip+=f.gzip;return m;},{})).sort(([a],[b])=>a.localeCompare(b)));
const careers=careerFiles.length?careerReport():null;
function careerReport(){
 const CEILING=32*MB,shipped=new Set(careerFiles.map(f=>f.asset)),byFile=new Map(careerInventory.files.map(f=>[f.file,f]));
 const canvases=careerInventory.sizes.portraitCanvases,largestPortrait=Math.max(...careerInventory.files.filter(f=>f.kind==='portrait').map(f=>f.decodedBytes));
 const portraitWidth=Math.max(...careerInventory.files.filter(f=>f.kind==='portrait').map(f=>f.width));
 const {uploadRows,meshBufferBytes}=careerInventory.sizes;
 const largest=kind=>Math.max(0,...careerInventory.files.filter(f=>f.kind===kind).map(f=>f.decodedBytes));
 const perCareer={},missing=[];let peak={career:null,node:null,bytes:0};
 for(const [id,career] of Object.entries(careerInventory.careers)){
  const own=[...new Set([...Object.values(career.nodes).flat(),...career.board])],fonts=careerInventory.fonts.filter(f=>shipped.has(f.file));
  for(const f of own)if(!shipped.has(f))missing.push(`${id}: ${f}`);
  const screens=Object.fromEntries(Object.entries(career.nodes).map(([node,list])=>{
   // A node that shows something before setting its own background keeps the previous scene: the largest background and every sprite count too.
   const inherited=career.inheritsScene.includes(node)?largest('background')+careerInventory.files.filter(f=>f.kind==='sprite').reduce((t,f)=>t+f.decodedBytes,0):0;
   const images=list.reduce((t,f)=>t+byFile.get(f).decodedBytes,0)+inherited;
   const {contexts,textures:layers}=career.mesh[node];
   const crops=list.map(f=>byFile.get(f)).filter(f=>f.kind==='mouth').sort((a,b)=>b.decodedBytes-a.decodedBytes);
   const patchTextures=crops.slice(0,contexts).reduce((total,f)=>total+f.decodedBytes,0);
   const still={images,canvases:canvases*largestPortrait,textures:0,drawingBuffers:0,buffers:0,contexts:0};
   const animated={images,canvases:contexts?uploadRows*portraitWidth*4:0,textures:layers*largestPortrait+patchTextures,
    drawingBuffers:contexts*largestPortrait,buffers:contexts*meshBufferBytes,contexts};
   const total=use=>use.images+use.canvases+use.textures+use.drawingBuffers+use.buffers;
   const modes={still:{...still,total:total(still)},animated:{...animated,total:total(animated)}};
   const bound=modes.animated.total>modes.still.total?modes.animated:modes.still;
   return [node,{...bound,modes}];
  }));
  const boardBytes=career.board.reduce((sum,file)=>sum+byFile.get(file).decodedBytes,0);
  screens.bacheca={images:boardBytes,canvases:0,textures:0,drawingBuffers:0,buffers:0,contexts:0,total:boardBytes};
  for(const [node,s] of Object.entries(screens))if(s.total>peak.bytes)peak={career:id,node,bytes:s.total};
  const downloaded=careerFiles.filter(f=>own.includes(f.asset)||fonts.some(x=>x.file===f.asset));
  perCareer[id]={downloadBytes:downloaded.reduce((t,f)=>t+f.bytes,0),downloadGzip:downloaded.reduce((t,f)=>t+f.gzip,0),files:downloaded.length,screens};
 }
 return {source:'DC11 (4) del piano CA-0: asset delle carriere fuori dalla build normale e dai suoi limiti; tetto di 32 MiB di texture decodificate per schermata (scena o bacheca), peso scaricato per carriera solo riportato',
  method:`per nodo: immagini e ritagli RGBA decodificati, massimo fra ${canvases} tele ferme e maglia WebGL (tele di riduzione a strisce, texture e ritagli, buffer di disegno RGBA e buffer della maglia). Bacheca: cornice e puntine RGBA, esclusi i filtri SVG interni al browser. Nessuna mipmap`,
  ceiling:CEILING,peak,margin:CEILING-peak.bytes,pass:peak.bytes<=CEILING&&missing.length===0,missing,perCareer,
  files:careerFiles.sort((a,b)=>a.file.localeCompare(b.file))};
}
const report={date:new Date().toISOString(),method:'gzip level 9 per actual file; conservative total includes every production file, even optional chunks and asset manifest; review PNGs excluded because not shipped; textures: raster header size (WebP, PNG, JPEG, GIF, AVIF) x 4 bytes (RGBA), no mipmaps counted; an unreadable raster file fails the run',jsGzip:js,totalGzip:total,textureDecodedBytes:textureBytes,textures,byType,budgets:{js:LIMITS.js,total:LIMITS.total,atlasSide:LIMITS.atlasSide,textureBytes:LIMITS.textureBytes},ceilingsC4:{source:'D9 of the C4 plan, revised by the owner on 3 November 2026 and by D197 (5) on 24 November 2026: only the decoded-texture ceiling (MiB, 48 for the Set Base); JS and total have the hard limits only',...ceilingStatus,pass:ceilingsPass},limitsPass,pass:limitsPass&&ceilingsPass,files,...(careers?{careers}:{})};
const sizeDir=process.env.BM_OUT??'../docs/reports/client-c2';await mkdir(sizeDir,{recursive:true});await writeFile(`${sizeDir}/size.json`,JSON.stringify(report,null,2));
console.log(JSON.stringify({jsGzip:js,totalGzip:total,textureDecodedBytes:textureBytes,limitsPass,ceilingsC4:Object.fromEntries(Object.entries(ceilingStatus).map(([k,v])=>[k,`${v.usedPercent}% of ${v.ceiling}, margin ${v.margin}`])),ceilingsPass,
 ...(careers?{careers:{peak:careers.peak,margin:careers.margin,pass:careers.pass,download:Object.fromEntries(Object.entries(careers.perCareer).map(([k,v])=>[k,v.downloadBytes]))}}:{})}));
// Two distinct checks: the hard limits first, then the C4 ceilings, each with its own message.
assert.ok(limitsPass,'Budget C2 (JS 500 KB, total 4 MB, atlas 2048, textures 64 MB) exceeded');
assert.ok(ceilingsPass,`Tetto C4 (D9 rivista, D197 (5): textures ${CEILINGS.textureBytes/MB} MiB) exceeded: ${Object.entries(ceilingStatus).filter(([,v])=>!v.pass).map(([k,v])=>`${k} ${v.used} > ${v.ceiling}`).join(', ')}`);
// CA-0g G2: the careers check, only when the build has career assets.
if(careers)assert.ok(careers.pass,`Carriere (DC11 (4)): ${careers.missing.length?`asset mancanti in dist: ${careers.missing.join(', ')}`:`picco per schermata ${careers.peak.bytes} > ${careers.ceiling} (${careers.peak.career} ${careers.peak.node})`}`);
