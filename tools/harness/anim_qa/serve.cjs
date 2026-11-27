// Serves the sparse Bannon checkout; any repo path missing locally is pulled from git (origin/main or REF) into a cache.
const http=require('http'),fs=require('fs'),path=require('path'),{execFile}=require('child_process');
const ROOT=process.env.ROOT||'/workspace/ban1', CACHE=process.env.CACHE||'/workspace/ban1_cache', REF=process.env.REF||'origin/main';
const PORT=+process.env.PORT||8765;
const tree=new Set(fs.readFileSync('/tmp/files.txt','utf8').split('\n'));
const MIME={'.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.json':'application/json','.glb':'model/gltf-binary','.png':'image/png','.jpg':'image/jpeg','.webp':'image/webp','.css':'text/css','.svg':'image/svg+xml','.wasm':'application/wasm','.mp3':'audio/mpeg','.ogg':'audio/ogg','.wav':'audio/wav'};
const pending={}; const log=fs.createWriteStream(CACHE+'/requests.log',{flags:'a'});
function fetchBlob(rel){ if(pending[rel]) return pending[rel];
  return pending[rel]=new Promise((res)=>{ const out=path.join(CACHE,rel); fs.mkdirSync(path.dirname(out),{recursive:true});
    execFile('git',['-C',ROOT,'cat-file','blob',REF+':'+rel],{encoding:'buffer',maxBuffer:1<<30},(e,so)=>{ if(e){res(null);return;} fs.writeFileSync(out,so); res(out);});});}
http.createServer(async(req,res)=>{ let p=decodeURIComponent(req.url.split('?')[0]); if(p==='/')p='/BANNON_v150.html'; const rel=p.replace(/^\/+/,'');
  let f=path.join(ROOT,rel); let src='local';
  if(!fs.existsSync(f)||fs.statSync(f).isDirectory()){ f=path.join(CACHE,rel); src='cache';
    if(!fs.existsSync(f)){ if(tree.has(rel)){ src='git'; f=await fetchBlob(rel);} else f=null; } }
  log.write(`${src} ${f?200:404} ${rel}\n`);
  if(!f){res.writeHead(404);return res.end('nf');}
  res.writeHead(200,{'Content-Type':MIME[path.extname(f).toLowerCase()]||'application/octet-stream','Access-Control-Allow-Origin':'*','Cache-Control':'no-cache'});
  fs.createReadStream(f).pipe(res);
}).listen(PORT,()=>console.log('serving',PORT));
