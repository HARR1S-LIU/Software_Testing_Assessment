import json, os, subprocess, urllib.request, urllib.error, uuid
from pathlib import Path

base=os.environ.get('ST_BASE_URL','http://localhost:55000')
evidence=Path(os.environ.get('ST_EVIDENCE_DIR','st-portfolio/evidence/system'))
evidence.mkdir(parents=True,exist_ok=True)
manifest_no=str(uuid.uuid4())
carrier_id=str(uuid.uuid4())
raw=('''{\n  "manifestNo": "%s",\n  "carrier": {"carrierId": "%s", "name": "ST Test Carrier", "contactEmail": "ops@example.com"},\n  "dispatchDate": "2026-11-20",\n  "originWarehouse": "EDI-01",\n  "parcels": [{"tariffCode":"TRF-1","weightKg":2.5},{"tariffCode":"TRF-350","weightKg":1.0}],\n  "carrierInternalNotes": "Preserve  two spaces and this field"\n}\n''' % (manifest_no,carrier_id)).encode()
(evidence/'submitted-manifest.json').write_bytes(raw)

def req(method,path,data=None):
    request=urllib.request.Request(base+path,data=data,method=method,headers={'Content-Type':'application/json'} if data is not None else {})
    try:
        with urllib.request.urlopen(request,timeout=20) as response:
            return response.status,response.read()
    except urllib.error.HTTPError as error:
        return error.code,error.read()

def check(label,condition):
    if not condition: raise AssertionError(label)
    print('PASS',label)

health_status,health=req('GET','/actuator/health')
check('health UP',health_status==200 and json.loads(health)['status']=='UP')
post_status,post_body=req('POST','/dispatch/manifests',raw)
(evidence/'registration-response.json').write_bytes(post_body)
check('registration 201',post_status==201)
record=json.loads(post_body)
check('two parcels retained',record['parcelCount']==2 and len(record['parcels'])==2)
check('unknown tariff UNRATED',record['parcels'][1]['rating']=='UNRATED' and record['parcels'][1]['tariffCode']=='TRF-350' and record['parcels'][1]['charge'] is None)
check('rated total 8.25',abs(float(record['totalCharge'])-8.25)<0.001)
ref=record['shipmentRef']; key=record['manifestKey']
summary_status,summary_body=req('GET','/shipments/'+ref)
check('shipment summary 200',summary_status==200 and json.loads(summary_body)['manifestKey']==key)
archive_status,archive_body=req('GET','/shipments/'+ref+'/manifest')
(evidence/'retrieved-manifest.json').write_bytes(archive_body)
check('API manifest byte equality',archive_status==200 and archive_body==raw)
list_status,list_body=req('GET','/carriers/'+carrier_id+'/shipments')
check('carrier list contains shipment',list_status==200 and any(x['shipmentRef']==ref for x in json.loads(list_body)))

subprocess.run(['docker','exec',os.environ.get('ST_LOCALSTACK_CONTAINER','stportfolio-localstack-1'),'awslocal','s3api','get-object','--bucket','campusshop-dispatch-manifests','--key',key,'/tmp/st-evidence.json'],check=True,capture_output=True)
subprocess.run(['docker','cp','stportfolio-localstack-1:/tmp/st-evidence.json',str(evidence/'s3-manifest.json')],check=True,capture_output=True)
check('S3 manifest byte equality',(evidence/'s3-manifest.json').read_bytes()==raw)
result=subprocess.run(['docker','exec',os.environ.get('ST_LOCALSTACK_CONTAINER','stportfolio-localstack-1'),'awslocal','dynamodb','get-item','--region','eu-central-1','--table-name','campusshop-shipments','--key',json.dumps({'shipmentRef':{'S':ref}})],check=True,capture_output=True,text=True)
(evidence/'dynamodb-item.json').write_text(result.stdout)
item=json.loads(result.stdout)['Item']
check('DynamoDB string and numeric fields',item['manifestNo']['S']==manifest_no and item['manifestKey']['S']==key and item['parcelCount']['N']=='2' and abs(float(item['totalCharge']['N'])-8.25)<0.001)
duplicate_status,duplicate_body=req('POST','/dispatch/manifests',raw)
check('duplicate 409',duplicate_status==409 and json.loads(duplicate_body)['errorCode']=='DUPLICATE_MANIFEST')
delete_status,_=req('DELETE','/shipments/'+ref)
check('delete 204',delete_status==204)
after_status,after_body=req('GET','/shipments/'+ref)
check('post-delete 404',after_status==404 and json.loads(after_body)['errorCode']=='SHIPMENT_NOT_FOUND')
after_item=subprocess.run(['docker','exec',os.environ.get('ST_LOCALSTACK_CONTAINER','stportfolio-localstack-1'),'awslocal','dynamodb','get-item','--region','eu-central-1','--table-name','campusshop-shipments','--key',json.dumps({'shipmentRef':{'S':ref}})],check=True,capture_output=True,text=True)
check('DynamoDB item removed after delete',not json.loads(after_item.stdout or '{}').get('Item'))
after_object=subprocess.run(['docker','exec',os.environ.get('ST_LOCALSTACK_CONTAINER','stportfolio-localstack-1'),'awslocal','s3api','head-object','--bucket','campusshop-dispatch-manifests','--key',key],capture_output=True,text=True)
check('S3 object removed after 204',after_object.returncode != 0 and ('404' in after_object.stderr or 'Not Found' in after_object.stderr))
(evidence/'result.json').write_text(json.dumps({'result':'PASS','shipmentRef':ref,'manifestNo':manifest_no,'carrierId':carrier_id,'manifestKey':key,'checks':15},indent=2)+'\n')
print('RESULT PASS',ref)
