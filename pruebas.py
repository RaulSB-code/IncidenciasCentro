import json, uuid, urllib.request, urllib.error
BASE='http://localhost:8082'
def req(method,path,data=None,token=None,expected=200):
    headers={}
    if data is not None: headers['Content-Type']='application/json'
    if token: headers['Authorization']='Bearer '+token
    r=urllib.request.Request(BASE+path,data=None if data is None else json.dumps(data).encode(),headers=headers,method=method)
    try:
        with urllib.request.urlopen(r,timeout=15) as resp: code,body=resp.status,resp.read()
    except urllib.error.HTTPError as e: code,body=e.code,e.read()
    assert code==expected, f'{method} {path}: esperado {expected}, recibido {code}: {body[:300]}'
    print(code,method,path)
    try:return json.loads(body)
    except (ValueError,TypeError):return None
suffix=uuid.uuid4().hex[:8]
accounts={}
for name in ['ana','luis','tecnico','admin']:
    data={'nombre':name,'email':f'{name}-{suffix}@ejemplo.test','password':'Prueba123'}
    u=req('POST','/auth/register',{**data,'rol':'ROLE_ADMIN'},expected=201)
    assert u['rol']=='ROLE_USER' and 'password' not in u
    accounts[name]=(data,u['id'])
def login(name):
    d,_=accounts[name]; return req('POST','/auth/login',{'email':d['email'],'password':d['password']})['token']
print("Ejecuta en MySQL: UPDATE usuarios SET rol='ROLE_ADMIN' WHERE email='"+accounts['admin'][0]['email']+"';")
input('Pulsa Enter después de ejecutar el SQL y confirmar los cambios: ')
a,l,t,admin=map(login,['ana','luis','tecnico','admin'])
req('GET','/incidencias',expected=401);req('GET','/incidencias',token='invalido',expected=401)
req('POST','/auth/login',{'email':accounts['ana'][0]['email'],'password':'incorrecta'},expected=401)
ida=req('POST','/incidencias',{'titulo':'Avería A','descripcion':'Prueba'},a,201)
idb=req('POST','/incidencias',{'titulo':'Avería B','descripcion':'Prueba'},l,201)
assert ida['autorId']==accounts['ana'][1] and ida['estado']=='ABIERTA'
assert idb['autorId']==accounts['luis'][1]
x,y=ida['id'],idb['id']
assert {i['id'] for i in req('GET','/incidencias',token=a)}=={x}
req('GET',f'/incidencias/{x}',token=a);req('GET',f'/incidencias/{y}',token=a,expected=403)
req('PATCH',f'/incidencias/{x}/estado',{'estado':'RESUELTA'},a,403)
req('DELETE',f'/incidencias/{x}',token=a,expected=403)
req('GET','/usuarios',token=a,expected=403)
tid=accounts['tecnico'][1]
req('PATCH',f'/usuarios/{tid}/rol',{'rol':'ROLE_ADMIN'},a,403)
req('PATCH',f'/usuarios/{tid}/rol',{'rol':'ROLE_INVENTADO'},admin,400)
req('PATCH',f'/usuarios/{tid}/rol',{'rol':'ROLE_TECNICO'},admin)
req('PATCH',f'/incidencias/{x}/estado',{'estado':'RESUELTA'},t,403) # token anterior
newt=login('tecnico')
assert {x,y}.issubset({i['id'] for i in req('GET','/incidencias',token=newt)})
req('PATCH',f'/incidencias/{x}/estado',{'estado':'RESUELTA'},newt)
req('DELETE',f'/incidencias/{x}',token=newt,expected=403)
req('GET','/usuarios',token=newt,expected=403)
assert all('password' not in u for u in req('GET','/usuarios',token=admin))
req('DELETE',f'/incidencias/{x}',token=admin,expected=204)
req('GET',f'/incidencias/{x}',token=admin,expected=404)
input('Reinicia ahora el backend sin cambiar clave. Pulsa Enter cuando esté listo: ')
req('GET','/incidencias',token=a)
print('Pruebas del script superadas. Caducidad y frontend se comprueban manualmente.')
