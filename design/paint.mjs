import {writeFileSync,mkdirSync} from "node:fs"
import {execFileSync} from "node:child_process"
const dir="src/main/resources/assets/almost_minecraft_dungeons/textures/gui/"
mkdirSync(dir,{recursive:true})
const grad=(id,colors,radial=false)=>{
 const tag=radial?'radialGradient':'linearGradient'
 return '<'+tag+' id="'+id+'" '+(radial?'cx=".48" cy=".35" r=".72"':'x2="0" y2="1"')+'>'+colors.split(' ').map((color,i,a)=>'<stop offset="'+i/(a.length-1)+'" stop-color="#'+color+'"/>').join('')+'</'+tag+'>'
}
const defs=grad('metal','eff7ed 99a6a8 606d72 343d46 89949b')+grad('ruby','ff8588 f6364b dc1536 8d001a',true)+grad('ice','d4ffff 5bd9ff 208cea 0e3c9c',true)+grad('pit','192129 070b0e 172029')+grad('gold','fffcef ffe3a1 ff9a30')+grad('rim','93afb5 36424a 1e252a')+grad('tile','202c32 0f161b 090e13')+grad('lit','48727b 213c45 0b171f')+grad('sky','114d61 0d3044 051423 030811')+grad('switch','04dc9a 00835d')
function paint(name,w,h,body,scale=5){
 const out=dir+name+'.png'
 execFileSync('inkscape',['--pipe','-o',out],{input:'<svg xmlns="http://www.w3.org/2000/svg" width="'+w*scale+'" height="'+h*scale+'" viewBox="0 0 '+w+' '+h+'"><defs>'+defs+'</defs>'+body+'</svg>'})
 writeFileSync(out+'.mcmeta','{"texture":{"blur":true,"clamp":true}}\n')
}
const path=(d,c,s="none",w=0,a=1)=>'<path d="'+d+'" fill="'+c+'" stroke="'+s+'" stroke-width="'+w+'" opacity="'+a+'"/>'
const metal='url(#metal)', dark='#04070b'
for(const heart of [true,false]){
 const name=heart?'heart':'dash'
 const edge=heart?'M2 12L17 2 32 10 47 2 62 12V38L32 58 2 38Z':'M6 16L32 1 58 16V44L32 59 6 44Z'
 const inside=heart?'M7 15L17 8 32 16 47 8 57 15V35L32 52 7 35Z':'M11 19L32 7 53 19V41L32 53 11 41Z'
 const glint=heart?'M2 12L17 2 32 10 47 2 62 12 57 15 47 8 32 16 17 8 7 15Z':'M6 16L32 1 58 16 53 19 32 7 11 19Z'
 paint(name,64,60,path(edge,metal,dark,2)+path(glint,'#ffffff','#151c21',.45,.32)+path(inside,'url(#pit)',dark,2))
 paint(name+'_fill',64,60,path(inside,heart?'url(#ruby)':'url(#ice)',heart?'#60071a':'#0a2856',.8)+
 path(heart?'M8 16L17 9 32 17 47 9 56 16 47 12 32 20 17 12Z':'M12 20L32 8 52 20 32 12Z','#fff','none',0,.32)+
 path(heart?'M8 34L32 47 56 34 32 51Z':'M12 40L32 48 52 40 32 52Z','#100622','none',0,.2))
}
for(const lit of [false,true]){
 paint(lit?'active':'slot',32,32,path('M1 1H31V31H1Z',lit?'url(#gold)':'url(#rim)',dark,1.4)+path('M4 4H28V28H4Z',lit?'url(#lit)':'url(#tile)',dark,1.3)+path('M1 1L4 4H28L31 1Z','#fff','none',0,.25)+path('M1 31L4 28H28L31 31Z','#000','none',0,.36))
 paint(lit?'on':'off',32,12,path('M1 1H31V11H1Z',lit?'url(#switch)':'url(#rim)',dark,1)+path(lit?'M21 .5H30V11.5H21Z':'M2 .5H11V11.5H2Z','#ecf4ee','#42505a',.6))
 paint(lit?'aim':'pointer',20,20,path('M1 1L18 9 11 11 9 18Z',lit?'url(#gold)':metal,dark,2)+path('M2 2L17 9 9 9Z','#fff'))
}
paint('base',460,26,path('M1 13L9 1H451L459 13 451 25H9Z','url(#pit)','#080a0d',2)+path('M2 13L9 1H451L458 13','none','#acbfc2',.7))
for(let i=1;i<=9;i++)paint('n'+i,12,12,'<rect x=".5" y=".5" width="11" height="11" rx="2" fill="#faf7ef" stroke="#181415"/><text x="6" y="9.3" text-anchor="middle" font-family="DejaVu Sans" font-weight="bold" font-size="9">'+i+'</text>')
paint('sky',640,320,path('M0 0H640V320H0Z','url(#sky)')+
 path('M0 160L83 86 143 122 210 63 292 160 392 111 478 163 546 92 640 133V320H0Z','#08192b','none',0,.36)+
 path('M0 201L74 166 147 190 265 142 349 199 495 143 542 159 640 95V320H0Z','#030b14','none',0,.4)+
 Array.from({length:53},(_,i)=>'<circle cx="'+((i*179)%640)+'" cy="'+(22+i*i%240)+'" r="'+(.4+i%4*.22)+'" fill="#a2e8fc" opacity=".22"/>').join(''),3)
