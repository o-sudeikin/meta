# Receiving messages
## Sample messages

Messages vary depending on type.

### Sample text message

```json
{
  "specversion": "1.0",
  "id": "fd912165-5e7a-4799-b7e2-c8d0779a19aa",
  "source": "sms-portal-whatsapp",
  "type": "text",
  "datacontenttype": "application/json",
  "time": "2023-11-01T16:24:25.749+01:00",
  "data": {
    "tenantId": "7f7d317e-c7eb-47a7-a4f2-24f1cd7ffc7a",
    "accountId": "7f7d317e-c7eb-47a7-a4f2-24f1cd7ffc7a",
    "messageId": "3959e0e1-3fef-4bb6-b069-bed6b1dbd53a",
    "message": {
      "text": "test message"
    }
  }
}
```

### Sample image message

```json
{
  "specversion": "1.0",
  "id": "43a9b57b-09e5-409f-8116-182c149e23eb",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2023-10-09T08:09:52.841+02:00",
  "data": {
    "channel": "WHATSAPP",
    "tenantId": "043aaa40-e713-495f-8be0-4cbc5395fea7",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "messageTime": 1699526023254,
    "message": {
      "type": "image",
      "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/163ab3fa-3660-48e7-a1d8-5a5a13cf9036",
      "caption": "hello there",
      "media": [
        {
          "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/163ab3fa-3660-48e7-a1d8-5a5a13cf9036",
          "caption": "hello there"
        }
      ]
    }
  }
} 
```
### Sample video message

```json
{
  "specversion": "1.0",
  "id": "4280bca2-30cd-497c-847f-a414ca35d855",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2023-10-09T08:10:46.447+02:00",
  "data": {
    "channel": "WHATSAPP",
    "tenantId": "043aaa40-e713-495f-8be0-4cbc5395fea7",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "messageTime": 1699526023254,
    "message": {
      "type": "video",
      "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/86917a79-70df-4ed3-972d-4f4d0e09114c",
      "caption": "hello there",
      "media": [
        {
          "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/86917a79-70df-4ed3-972d-4f4d0e09114c",
          "caption": "hello there"
        }
      ]
    }
  }
}
```

### Sample document message

```json
{
  "specversion": "1.0",
  "id": "0064169e-ac8a-4fdc-afae-1a5713dc9c46",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2023-10-09T08:11:36.468+02:00",
  "data": {
    "channel": "WHATSAPP",
    "tenantId": "043aaa40-e713-495f-8be0-4cbc5395fea7",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "messageTime": 1699526023254,
    "message": {
      "type": "document",
      "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/bc2a2f82-f603-4417-b5eb-d5ffb5fe0c1d",
      "caption": "hello there",
      "filename": "newspaper.png",
      "media": [
        {
          "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/bc2a2f82-f603-4417-b5eb-d5ffb5fe0c1d",
          "caption": "hello there",
          "filename": "newspaper.png"
        }
      ]
    }
  }
} 
```

### Sample location message

```json
{
  "specversion": "1.0",
  "id": "78498a82-e651-46a4-be41-f6381a86df83",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2023-10-09T08:13:59.306+02:00",
  "data": {
    "channel": "WHATSAPP",
    "tenantId": "043aaa40-e713-495f-8be0-4cbc5395fea7",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "messageTime": 1699526023254,
    "message": {
      "type": "location",
      "longitude": "18.605004087403",
      "latitude": "53.010309353991",
      "name": "Pomnik Mikolaja Kopernika",
      "address": "Rynek Staromiejski, Toruń, Województwo kujawsko-pomorskie"
    }
  }
} 
```
## Marking received message as read
### Sample message

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessageStatus",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "WHATSAPP",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "messageStatus": "READ"
  }
} 
```
