# Local demonstration token; not an OAuth authorization server.
import base64, json, hmac, hashlib, os, time
enc=lambda b:base64.urlsafe_b64encode(b).rstrip(b'=').decode()
secret=os.getenv('JWT_SECRET','local-classroom-demo-secret-change-me-123456789')
now=int(time.time())
body=enc(json.dumps({'alg':'HS256','typ':'JWT'}).encode())+'.'+enc(json.dumps({'iss':'osrs-classroom','sub':'student','iat':now,'exp':now+3600}).encode())
print(body+'.'+enc(hmac.new(secret.encode(),body.encode(),hashlib.sha256).digest()))
