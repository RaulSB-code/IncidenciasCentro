// El frontend solo muestra opciones. La API siempre comprueba permisos.
const $ = id => document.getElementById(id);
let token = sessionStorage.getItem('jwt') || '';
let roles = [];
const estados = ['ABIERTA', 'EN_PROCESO', 'RESUELTA'];
const rolesValidos = ['ROLE_USER', 'ROLE_TECNICO', 'ROLE_ADMIN'];
const esAdmin = () => roles.includes('ROLE_ADMIN');
const puedeCambiar = () => esAdmin() || roles.includes('ROLE_TECNICO');
function mensaje(texto, error=false) { $('mensaje').textContent=texto; $('mensaje').classList.toggle('error',error); }
function payload(jwt) {
  const parte=jwt.split('.')[1].replace(/-/g,'+').replace(/_/g,'/');
  const bytes=Uint8Array.from(atob(parte.padEnd(Math.ceil(parte.length/4)*4,'=')), c=>c.charCodeAt(0));
  return JSON.parse(new TextDecoder().decode(bytes));
}
async function api(ruta, metodo='GET', datos) {
  const headers={};
  if (token && !ruta.startsWith('/auth/')) headers.Authorization='Bearer '+token;
  if(datos!==undefined) headers['Content-Type']='application/json';
  const r=await fetch(ruta,{method:metodo,headers,body:datos===undefined?undefined:JSON.stringify(datos)});
  const texto=await r.text(); let valor;
  try { valor=JSON.parse(texto); } catch { valor=texto; }
  if(!r.ok) {
    if(r.status===401 && !ruta.startsWith('/auth/')) cerrar();
    let detalle=typeof valor==='object' && valor!==null ? (valor.error || valor.message || Object.entries(valor).map(([k,v])=>k+': '+v).join(', ')) : '';
    throw new Error(r.status+' '+(r.status===401?'No autenticado':r.status===403?'Sin permiso':r.status===404?'No encontrado':r.status===400?'Datos incorrectos':r.status===409?'Conflicto':'Error')+(detalle?' — '+detalle:''));
  }
  return valor;
}
function cerrar(){token='';roles=[];sessionStorage.removeItem('jwt');$('panel').hidden=true;$('acceso').hidden=false;$('salir').hidden=true;$('sesion').textContent='';$('incidencias').replaceChildren();$('usuarios').replaceChildren();}
function elemento(tag,texto,clase){const e=document.createElement(tag);if(texto!==undefined)e.textContent=texto;if(clase)e.className=clase;return e;}
function boton(texto,accion,clase){const b=elemento('button',texto,clase);b.type='button';b.addEventListener('click',()=>ejecutar(accion));return b;}
function selector(opciones,actual){const s=document.createElement('select');for(const v of opciones){const o=elemento('option',v);o.value=v;s.append(o);}s.value=actual;return s;}
async function ejecutar(accion){try{await accion();}catch(e){mensaje(e.message,true);}}
async function actualizar(){
 const datos=await api('/incidencias');
 const cont=$('incidencias');cont.replaceChildren();
 if(!datos.length)cont.append(elemento('p','Todavía no hay incidencias.'));
 for(const i of datos){
  const item=elemento('article',undefined,'item');item.append(elemento('h3','#'+i.id+' · '+i.titulo),elemento('p',i.descripcion),elemento('p','Autor: '+i.autorNombre+' · '+i.fechaCreacion.replace('T',' '),'meta'),elemento('p',i.estado,'estado'));
  const controles=elemento('div',undefined,'fila');
  if(puedeCambiar()){const sel=selector(estados,i.estado);sel.setAttribute('aria-label','Estado');controles.append(sel,boton('Guardar estado',async()=>{await api('/incidencias/'+i.id+'/estado','PATCH',{estado:sel.value});await actualizar();mensaje('Estado actualizado');}));}
  if(esAdmin())controles.append(boton('Eliminar',async()=>{if(confirm('¿Eliminar incidencia #'+i.id+'?')){await api('/incidencias/'+i.id,'DELETE');await actualizar();mensaje('Incidencia eliminada');}},'borrar'));
  item.append(controles);cont.append(item);
 }
 if(esAdmin())await cargarUsuarios();
}
async function cargarUsuarios(){const usuarios=await api('/usuarios');const cont=$('usuarios');cont.replaceChildren();for(const u of usuarios){const item=elemento('article',undefined,'item');const sel=selector(rolesValidos,u.rol);sel.setAttribute('aria-label','Rol de '+u.nombre);item.append(elemento('h3',u.nombre),elemento('p',u.email+' · '+u.rol,'meta'),sel,boton('Cambiar rol',async()=>{await api('/usuarios/'+u.id+'/rol','PATCH',{rol:sel.value});await cargarUsuarios();mensaje('Rol actualizado. Los JWT emitidos antes conservan sus permisos hasta caducar o iniciar sesión otra vez.');}));cont.append(item);}}
async function entrar(){const p=payload(token);if(!p.exp || p.exp*1000<=Date.now()) {cerrar();throw new Error('Token caducado. Inicia sesión.');}roles=Array.isArray(p.roles)?p.roles:[];$('sesion').textContent=p.nombre+' · '+roles.join(', ');$('acceso').hidden=true;$('panel').hidden=false;$('salir').hidden=false;$('admin').hidden=!esAdmin();$('tituloLista').textContent=puedeCambiar()?'Todas las incidencias':'Mis incidencias';await actualizar();}
$('login').addEventListener('submit',e=>{e.preventDefault();ejecutar(async()=>{const datos=Object.fromEntries(new FormData(e.target));const r=await api('/auth/login','POST',datos);token=r.token;sessionStorage.setItem('jwt',token);e.target.reset();await entrar();mensaje('Sesión iniciada');});});
$('registro').addEventListener('submit',e=>{e.preventDefault();ejecutar(async()=>{await api('/auth/register','POST',Object.fromEntries(new FormData(e.target)));e.target.reset();mensaje('Cuenta creada. Ya puedes iniciar sesión.');});});
$('crear').addEventListener('submit',e=>{e.preventDefault();ejecutar(async()=>{await api('/incidencias','POST',Object.fromEntries(new FormData(e.target)));e.target.reset();await actualizar();mensaje('Incidencia creada');});});
$('actualizar').addEventListener('click',()=>ejecutar(actualizar));$('salir').addEventListener('click',()=>{cerrar();mensaje('Sesión cerrada');});if(token)ejecutar(async()=>{try{await entrar();}catch(e){cerrar();throw e;}});
