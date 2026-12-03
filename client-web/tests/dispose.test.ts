// SB-33m: what the scene destroys takes its Graphics contexts with it. With `{children: true}` alone, Pixi 8.22 keeps the context
// of every Graphics alive (and registered in the renderer's GraphicsContextSystem with its geometry): the heap grew by about
// 100 MB a turn. The heap after GC over 15 turns is measured by tools/heap-probe.mjs; this is the cheap guard.
import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import {Container,Graphics,Sprite,Text,Texture} from 'pixi.js';
import {DISPOSE,dispose} from '../src/dispose.ts';

const tree=()=>{const root=new Container(),inner=new Container(),a=new Graphics().rect(0,0,10,10).fill(0xff0000),b=new Graphics().circle(0,0,4).stroke({color:0,width:1});
 inner.addChild(b);root.addChild(a,inner,new Sprite(Texture.WHITE));return {root,contexts:[a.context,b.context]};};

test('dispose destroys the context of every Graphics in the subtree, nested ones included',()=>{
 const {root,contexts}=tree();dispose(root);
 assert.ok(root.destroyed);assert.deepEqual(contexts.map(c=>c.destroyed),[true,true]);
});

test('dispose leaves shared textures alone',()=>{
 const {root}=tree();dispose(root);assert.ok(!Texture.WHITE.destroyed);assert.equal(DISPOSE.children,true);
});

test('the destruction the scene used before (children only) leaves the contexts alive: the leak this guards against',()=>{
 const {root,contexts}=tree();root.destroy({children:true});assert.deepEqual(contexts.map(c=>c.destroyed),[false,false]);
});

test('scene.ts destroys Pixi nodes only through dispose',()=>{
 const src=readFileSync(new URL('../src/scene.ts',import.meta.url),'utf8');
 assert.deepEqual(src.match(/\.destroy\(\{[^}]*\}\)/g)??[],[],'a destroy with options outside dispose');
 for(const site of ['dispose(this.ghost)','dispose(f)','this.fx.removeChildren().forEach(dispose)','this.retired.splice(0).forEach(dispose)','[...this.retired,...this.retiring].forEach(dispose)'])
  assert.ok(src.includes(site),site);
});

test('Text nodes are destroyed by dispose without errors',()=>{
 const c=new Container();c.addChild(new Text({text:'x'}));assert.doesNotThrow(()=>dispose(c));
});
