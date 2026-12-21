import json, urllib.request, urllib.error, time
BASE='http://localhost:8888'
def call(url,data=None):
    req=urllib.request.Request(url, data=None if data is None else json.dumps(data).encode(),
        headers={'Content-Type':'application/json'},method='GET' if data is None else 'POST')
    try:
        with urllib.request.urlopen(req,timeout=20) as res:
            return res.status,json.load(res)
    except urllib.error.HTTPError as e:
        return e.code,e.read().decode()
def get(path):
    code, data=call(BASE+path)
    assert code==200,(code,data)
    return data
if __name__=='__main__':
    clients=get('/SERVICE-CLIENT/api/client')
    assert len(clients)>=3 and clients[0]['nom'],clients
    client=get('/SERVICE-CLIENT/api/client/1')
    assert client['id']==1,client
    cars=get('/SERVICE-CAR/api/car')
    assert len(cars)>=3 and cars[0]['client']['id']==client['id'] and cars[0]['client']['name']==client['nom'],cars
    car=get('/SERVICE-CAR/api/car/1')
    assert car['id']==1 and car['client']['name']==client['nom'],car
    code,direct=call('http://localhost:8082/api/car/1')
    assert code==200 and direct==car,direct
    routes=get('/actuator/gateway/routes')
    assert any(x.get('uri')=='lb://SERVICE-CLIENT' for x in routes),routes
    assert any(x.get('uri')=='lb://SERVICE-CAR' for x in routes),routes
    code,created=call(BASE+'/SERVICE-CLIENT/api/client',{'nom':'Nadia TEST','age':25})
    assert code==201 and created['id'],created
    assert get('/SERVICE-CLIENT/api/client/'+str(created['id']))['nom']=='Nadia TEST'
    code,error=call(BASE+'/SERVICE-CLIENT/api/client/999999')
    assert code==404,code
    code,error=call(BASE+'/SERVICE-CAR/api/car/999999')
    assert code==404,code
    code,error=call(BASE+'/SERVICE-CLIENT/api/client',{'nom':'','age':-2})
    assert code==400,code
    print(json.dumps({'status':'PASS','client':client,'cars':cars,'routes':routes,'created':created,'checks':['GET client list','GET client id','GET car list + correlated client','GET car id','GET car directly','Eureka dynamic routes','POST client (201)','GET created client','GET missing client (404)','GET missing car (404)','POST invalid client (400)']},ensure_ascii=False,indent=2))
