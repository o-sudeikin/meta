# Receiving messages

#### Queue name:
- `sms.portal.whatsapp.incoming.receive-message.queue`

## Sample messages

Messages vary depending on type.

### Sample text message

```json
{
  "specversion": "1.0",
  "id": "aee5f102-e067-4e8a-bd6f-53e02a457431",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2023-11-26T20:47:31.063+01:00",
  "data": {
    "clientMessageUniqueId": "e964fdaa-16a2-4c8c-869d-ae4a459b3d17",
    "destination": "7212979158713507",
    "channel": "MESSENGER",
    "tenantId": "4166be4b-65bc-40d2-b88e-f97616014215",
    "accountId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "messageTime": 1701028050995,
    "message": {
      "type": "text",
      "text": "test"
    }
  }
}
```

### Sample image message

```json
{
  "specversion": "1.0",
  "id": "8424c4d4-d6a4-43c6-b3ce-061b7bfc1c82",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2024-01-02T07:15:47.982+01:00",
  "data": {
    "clientMessageUniqueId": "1e828079-d666-47cf-a498-de390955f4c0",
    "destination": "7212979158713507",
    "channel": "MESSENGER",
    "tenantId": "0166be4b-65bc-40d2-b88e-f97616014215",
    "accountId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "messageTime": 1704176147596,
    "message": {
      "type": "image",
      "media": [{
        "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/1e828079-d666-47cf-a498-de390955f4c0"
      }
      ],
      "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/1e828079-d666-47cf-a498-de390955f4c0"
    }
  }
}
```
### Sample video message

```json
{
  "specversion": "1.0",
  "id": "8424c4d4-d6a4-43c6-b3ce-061b7bfc1c82",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2024-01-02T07:15:47.982+01:00",
  "data": {
    "clientMessageUniqueId": "1e828079-d666-47cf-a498-de390955f4c0",
    "destination": "7212979158713507",
    "channel": "MESSENGER",
    "tenantId": "0166be4b-65bc-40d2-b88e-f97616014215",
    "accountId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "messageTime": 1704176147596,
    "message": {
      "type": "video",
      "media": [{
        "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/1e828079-d666-47cf-a498-de390955f4c0"
      }
      ],
      "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/1e828079-d666-47cf-a498-de390955f4c0"
    }
  }
}
```

### Sample document message

```json
{
  "specversion": "1.0",
  "id": "ae1a93c2-8824-4638-b18e-909f71fa9f38",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2024-01-02T07:19:04.883+01:00",
  "data": {
    "clientMessageUniqueId": "c5985a6b-2900-4323-be2e-87dcaa32c604",
    "destination": "7212979158713507",
    "channel": "MESSENGER",
    "tenantId": "0166be4b-65bc-40d2-b88e-f97616014215",
    "accountId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "messageTime": 1704176344570,
    "message": {
      "type": "document",
      "filename": "137376-ProductSheet.pdf",
      "media": [{
        "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/c5985a6b-2900-4323-be2e-87dcaa32c604",
        "filename": "137376-ProductSheet.pdf"
      }
      ],
      "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/c5985a6b-2900-4323-be2e-87dcaa32c604"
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
    "channel": "MESSENGER",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "messageStatus": "READ"
  }
} 
```
