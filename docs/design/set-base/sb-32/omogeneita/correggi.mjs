import {createRequire} from 'node:module';
import {readFile,writeFile,mkdir} from 'node:fs/promises';
import {createHash} from 'node:crypto';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
const here=path.dirname(fileURLToPath(import.meta.url)), root=path.resolve(here,'../../../../..'), base=path.dirname(here);
const sharp=createRequire(import.meta.url)(path.join(root,'client-c0/revision/node_modules/sharp'));
const p=JSON.parse(await readFile(path.join(here,'parametri.json'),'utf8'));
const inv=JSON.parse(await readFile(path.join(base,'assets.json'),'utf8'));
const sha=b=>createHash('sha256').update(b).digest('hex');
const refbytes=await readFile(path.join(root,p.riferimento));
if(sha(refbytes)!==p.riferimentoSha256) throw Error('Impronta del riferimento diversa');
const lum=(r,g,b)=>.2126*r+.7152*g+.0722*b;
function hsv(r,g,b){const max=Math.max(r,g,b), min=Math.min(r,g,b), d=max-min; let h=0;if(d){if(max===r)h=60*((g-b)/d%6);else if(max===g)h=60*((b-r)/d+2);else h=60*((r-g)/d+4);if(h<0)h+=360;}return [h,max?d/max:0];}
async function measure(b){const {data}=await sharp(b).resize(p.misuraPx,p.misuraPx,{fit:'inside'}).removeAlpha().toColourspace('srgb').raw().toBuffer({resolveWithObject:true});let l=0,l2=0,s=0,w=0,n=data.length/3;for(let i=0;i<data.length;i+=3){let r=data[i]/255,g=data[i+1]/255,b=data[i+2]/255,x=lum(r,g,b);l+=x;l2+=x*x;s+=hsv(r,g,b)[1];w+=r-b;}l/=n;return {L:l,C:Math.sqrt(Math.max(0,l2/n-l*l)),S:s/n,W:w/n};}
const reference=await measure(refbytes), out=path.join(base,'omogenee'), previews=path.join(here,'anteprime');await mkdir(out,{recursive:true});await mkdir(previews,{recursive:true});
const clamp=x=>Math.max(p.fattoreMin,Math.min(p.fattoreMax,x)),clip=x=>Math.max(0,Math.min(1,x));
const records=[];
for(const t of inv.tiles){const original=await readFile(path.join(base,t.source));if(sha(original)!==t.sourceSha256)throw Error('Originale diverso: '+t.source);const before=await measure(original), excluded=p.esclusioni.includes(t.bindingName), duccio=p.saturazioneDuccio.classi.some(c=>c.endsWith('*')?t.bindingName.startsWith(c.slice(0,-1)):t.bindingName===c);
 const rawFactors={S:(reference.S/before.S)**p.forza,C:(reference.C/before.C)**p.forza,L:(reference.L/before.L)**p.forza};
 const factors={W:excluded?0:(reference.W-before.W)*p.forza/2,S:excluded?1:clamp(rawFactors.S),C:excluded?1:clamp(rawFactors.C),L:excluded?1:clamp(rawFactors.L)};
 const saturazionePrimaRegola=factors.S; if(duccio&&!excluded) factors.S=Math.max(p.saturazioneDuccio.minimo,factors.S);
 const clamps=Object.fromEntries(['S','C','L'].map(k=>[k,!excluded&&clamp(rawFactors[k])!==rawFactors[k]])); let corrected;
 if(excluded)corrected=original;else{const {data,info}=await sharp(original).removeAlpha().toColourspace('srgb').raw().toBuffer({resolveWithObject:true});
 for(let i=0;i<data.length;i+=3){let r=data[i]/255,g=data[i+1]/255,b=data[i+2]/255;
 r+=factors.W;b-=factors.W;let y=lum(r,g,b),sf=factors.S;
 r=y+(r-y)*sf;g=y+(g-y)*sf;b=y+(b-y)*sf;y=lum(r,g,b);const target=(y-before.L)*factors.C+before.L*factors.L,ratio=y>0?target/y:0;
 data[i]=Math.round(clip(r*ratio)*255);data[i+1]=Math.round(clip(g*ratio)*255);data[i+2]=Math.round(clip(b*ratio)*255);}
 corrected=await sharp(data,{raw:info}).png({compressionLevel:9,adaptiveFiltering:false}).toBuffer();}
 const name=path.parse(t.source).name;await writeFile(path.join(out,name+'.png'),corrected);await sharp(corrected).resize(p.misuraPx,p.misuraPx,{fit:'inside'}).webp({quality:80,effort:6}).toFile(path.join(previews,name+'.webp'));
 records.push({bindingName:t.bindingName,sourceSha256:t.sourceSha256,correttoSha256:sha(corrected),prima:before,dopo:await measure(corrected),fattori:factors,clamp:clamps,...(duccio?{regolaSaturazione:{prima:saturazionePrimaRegola,dopo:factors.S,modificato:saturazionePrimaRegola!==factors.S}}:{}),...(excluded?{esclusa:true}:{})});console.log(t.bindingName);
}
const median=(key,k)=>{const a=records.map(r=>r[key][k]).sort((a,b)=>a-b);return a[Math.floor(a.length/2)];};
const mediana=Object.fromEntries(['prima','dopo'].map(k=>[k,Object.fromEntries(['L','C','S','W'].map(x=>[x,median(k,x)]))]));
await writeFile(path.join(here,'misure.json'),JSON.stringify({riferimento:reference,mediana,immagini:records},null,2)+'\n');
