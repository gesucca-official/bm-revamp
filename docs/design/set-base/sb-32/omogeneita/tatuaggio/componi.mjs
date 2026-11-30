import { createRequire } from 'node:module';
import { readFile, writeFile } from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
const here = path.dirname(fileURLToPath(import.meta.url));
const root = path.resolve(here, '../../../../../..');
const sharp = createRequire(import.meta.url)(path.join(root, 'client-c0/revision/node_modules/sharp'));
const entries = JSON.parse(await readFile(path.join(here, 'rettangoli.json'), 'utf8'));
for (const {originale, modifica, destinazione, x, y, larghezza, altezza, sfumatura} of entries) {
  if (![x,y,larghezza,altezza,sfumatura].every(Number.isInteger) || x < 0 || y < 0 || larghezza < 1 || altezza < 1 || sfumatura < 0 || sfumatura > 8) throw Error('Rettangolo non valido');
  const original = await sharp(originale).ensureAlpha().raw().toBuffer({resolveWithObject:true});
  const edited = await sharp(modifica).ensureAlpha().raw().toBuffer({resolveWithObject:true});
  const {width,height,channels} = original.info;
  if (edited.info.width !== width || edited.info.height !== height || channels !== edited.info.channels || x+larghezza > width || y+altezza > height) throw Error('Dimensioni incompatibili');
  const result = Buffer.from(original.data);
  for (let j=0; j<altezza; j++) for (let i=0; i<larghezza; i++) {
    const distance = Math.min(i,j,larghezza-1-i,altezza-1-j);
    const alpha = sfumatura ? Math.min(1, (distance+1)/(sfumatura+1)) : 1;
    const pos = ((y+j)*width+x+i)*channels;
    for (let c=0;c<channels;c++) result[pos+c] = Math.round(original.data[pos+c]*(1-alpha)+edited.data[pos+c]*alpha);
  }
  for (let py=0;py<height;py++) for (let px=0;px<width;px++) if (px<x || px>=x+larghezza || py<y || py>=y+altezza) {
    const pos=(py*width+px)*channels;
    for(let c=0;c<channels;c++) if(result[pos+c]!==original.data[pos+c]) throw Error('Identità esterna fallita');
  }
  await sharp(result,{raw:original.info}).png({compressionLevel:9,adaptiveFiltering:false}).toFile(destinazione);
  console.log(`${destinazione}: identità esterna verificata`);
}
